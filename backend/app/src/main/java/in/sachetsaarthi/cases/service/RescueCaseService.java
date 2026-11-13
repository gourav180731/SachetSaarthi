package in.sachetsaarthi.cases.service;

import in.sachetsaarthi.cases.domain.*;
import in.sachetsaarthi.cases.repository.*;
import in.sachetsaarthi.irs.domain.OperationalAuditEvent;
import in.sachetsaarthi.irs.repository.OperationalAuditEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class RescueCaseService {

    private final RescueCaseRepository caseRepository;
    private final CaseStatusHistoryRepository historyRepository;
    private final CaseDispatchRecordRepository dispatchRepository;
    private final OperationalAuditEventRepository auditRepository;

    public RescueCaseService(RescueCaseRepository caseRepository,
                             CaseStatusHistoryRepository historyRepository,
                             CaseDispatchRecordRepository dispatchRepository,
                             OperationalAuditEventRepository auditRepository) {
        this.caseRepository = caseRepository;
        this.historyRepository = historyRepository;
        this.dispatchRepository = dispatchRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public RescueCase reportDistress(RescueCase distressCase, String actor) {
        if (distressCase.getId() == null) {
            distressCase.setId(UUID.randomUUID());
        }
        if (distressCase.getCaseNumber() == null || distressCase.getCaseNumber().isBlank()) {
            distressCase.setCaseNumber("CASE-" + System.currentTimeMillis() % 1000000);
        }

        // Automatic priority evaluation heuristic
        if (distressCase.getPriority() == null || distressCase.getPriority() == CasePriority.HIGH) {
            distressCase.setPriority(calculateSuggestedPriority(distressCase));
        }

        distressCase.setStatus(CaseStatus.RECEIVED);
        distressCase.setReportedAt(Instant.now());
        distressCase.setCreatedAt(Instant.now());
        distressCase.setUpdatedAt(Instant.now());

        // Privacy minimization: mask phone if plain
        if (distressCase.getCitizenPhoneMasked() != null && distressCase.getCitizenPhoneMasked().length() >= 10) {
            String p = distressCase.getCitizenPhoneMasked();
            distressCase.setCitizenPhoneMasked(p.substring(0, 5) + "XXXXX" + p.substring(Math.max(5, p.length() - 3)));
        }

        RescueCase saved = caseRepository.save(distressCase);

        // Record initial state in history
        recordHistory(saved.getId(), null, CaseStatus.RECEIVED, actor, "CITIZEN", "Distress report registered via " + saved.getChannel());
        recordAudit(saved.getIncidentId(), "DISTRESS_CASE_CREATED", actor,
                "New distress case: " + saved.getCaseNumber() + " (" + saved.getCategory() + ", Priority: " + saved.getPriority() + ")");
        return saved;
    }

    @Transactional
    public RescueCase transitionStatus(UUID caseId, CaseStatus toStatus, String actorName, String actorRole, String comments) {
        RescueCase existing = caseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Rescue case not found: " + caseId));

        CaseStatus fromStatus = existing.getStatus();
        if (fromStatus == toStatus) {
            return existing;
        }

        // Transition timestamp updates
        Instant now = Instant.now();
        switch (toStatus) {
            case ACKNOWLEDGED -> existing.setAcknowledgedAt(now);
            case VERIFIED -> existing.setVerifiedAt(now);
            case ARRIVED -> existing.setArrivedAt(now);
            case ASSISTANCE_PROVIDED -> existing.setAssistanceProvidedAt(now);
            case RESOLVED -> existing.setResolvedAt(now);
            default -> {}
        }

        existing.setStatus(toStatus);
        existing.setUpdatedAt(now);
        RescueCase saved = caseRepository.save(existing);

        recordHistory(caseId, fromStatus, toStatus, actorName, actorRole, comments);
        recordAudit(existing.getIncidentId(), "CASE_STATUS_TRANSITION", actorName,
                "Case " + existing.getCaseNumber() + " transitioned: " + fromStatus + " -> " + toStatus + " (" + comments + ")");
        return saved;
    }

    @Transactional
    public RescueCase assignTeam(UUID caseId, String teamName, String leadOfficer, String contactPhone, String actorName) {
        RescueCase existing = caseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Rescue case not found: " + caseId));

        existing.setAssignedTeamName(teamName);
        existing.setAssignedLeadOfficer(leadOfficer);
        existing.setAssignedContactPhone(contactPhone);
        existing.setStatus(CaseStatus.ASSIGNED);
        existing.setUpdatedAt(Instant.now());

        RescueCase saved = caseRepository.save(existing);
        recordHistory(caseId, existing.getStatus(), CaseStatus.ASSIGNED, actorName, "OPERATIONS",
                "Assigned to team: " + teamName + " (Lead: " + leadOfficer + ")");
        return saved;
    }

    @Transactional
    public CaseDispatchRecord recordDispatch(UUID caseId, UUID incidentId, String teamName,
                                             String leadOfficerName, String contactPhone,
                                             String equipmentDeployed, String authorizedBy, String notes) {
        RescueCase existing = caseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Rescue case not found: " + caseId));

        // Create official dispatch accountability record
        CaseDispatchRecord dispatch = new CaseDispatchRecord(
                UUID.randomUUID(), caseId, incidentId != null ? incidentId : existing.getIncidentId(),
                teamName, leadOfficerName, contactPhone, equipmentDeployed, authorizedBy, notes
        );
        CaseDispatchRecord saved = dispatchRepository.save(dispatch);

        // Update case state to DISPATCHED
        existing.setStatus(CaseStatus.DISPATCHED);
        existing.setDispatchedAt(Instant.now());
        existing.setAssignedTeamName(teamName);
        existing.setAssignedLeadOfficer(leadOfficerName);
        existing.setAssignedContactPhone(contactPhone);
        existing.setUpdatedAt(Instant.now());
        caseRepository.save(existing);

        recordHistory(caseId, CaseStatus.ASSIGNED, CaseStatus.DISPATCHED, authorizedBy, "OPERATIONS",
                "Team dispatched: " + teamName + ". Equipment: " + equipmentDeployed);
        recordAudit(existing.getIncidentId(), "TEAM_DISPATCHED", authorizedBy,
                "Dispatch recorded for Case " + existing.getCaseNumber() + " -> " + teamName);
        return saved;
    }

    @Transactional
    public RescueCase recordArrival(UUID caseId, String actorName, String notes) {
        RescueCase existing = caseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Rescue case not found: " + caseId));

        dispatchRepository.findFirstByCaseIdOrderByDispatchedAtDesc(caseId).ifPresent(d -> {
            d.setTeamArrivedAt(Instant.now());
            dispatchRepository.save(d);
        });

        return transitionStatus(caseId, CaseStatus.ARRIVED, actorName, "FIELD_LEAD",
                notes != null ? notes : "Team arrived at citizen rescue location.");
    }

    @Transactional
    public RescueCase resolveCase(UUID caseId, String outcomeDetails, String actorName) {
        RescueCase existing = caseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Rescue case not found: " + caseId));

        existing.setFinalOutcome(outcomeDetails);
        existing.setResolvedAt(Instant.now());

        dispatchRepository.findFirstByCaseIdOrderByDispatchedAtDesc(caseId).ifPresent(d -> {
            d.setMissionCompletedAt(Instant.now());
            dispatchRepository.save(d);
        });

        return transitionStatus(caseId, CaseStatus.RESOLVED, actorName, "OPERATIONS",
                "Case resolved. Outcome: " + outcomeDetails);
    }

    @Transactional(readOnly = true)
    public List<RescueCase> listCases(UUID incidentId, CaseStatus status, CasePriority priority) {
        if (incidentId != null && status != null) {
            return caseRepository.findByIncidentIdAndStatus(incidentId, status);
        }
        if (incidentId != null) {
            return caseRepository.findByIncidentId(incidentId);
        }
        if (status != null) {
            return caseRepository.findByStatus(status);
        }
        if (priority != null) {
            return caseRepository.findByPriority(priority);
        }
        return caseRepository.findTop50ByOrderByReportedAtDesc();
    }

    @Transactional(readOnly = true)
    public Optional<RescueCase> getCase(UUID id) {
        return caseRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<RescueCase> getCaseByNumber(String caseNumber) {
        return caseRepository.findByCaseNumber(caseNumber);
    }

    @Transactional(readOnly = true)
    public List<CaseStatusHistory> getCaseHistory(UUID caseId) {
        return historyRepository.findByCaseIdOrderByRecordedAtAsc(caseId);
    }

    @Transactional(readOnly = true)
    public List<CaseDispatchRecord> getCaseDispatches(UUID caseId) {
        return dispatchRepository.findByCaseId(caseId);
    }

    private CasePriority calculateSuggestedPriority(RescueCase c) {
        if (c.getCategory() == CaseCategory.TRAPPED_PERSON || c.getCategory() == CaseCategory.MEDICAL_EMERGENCY) {
            return CasePriority.CRITICAL;
        }
        if (c.getVulnerablePeopleDetails() != null && !c.getVulnerablePeopleDetails().isBlank()) {
            return CasePriority.CRITICAL;
        }
        if (c.getAffectedPeopleCount() >= 5) {
            return CasePriority.HIGH;
        }
        return CasePriority.MEDIUM;
    }

    private void recordHistory(UUID caseId, CaseStatus from, CaseStatus to, String actor, String role, String comments) {
        CaseStatusHistory h = new CaseStatusHistory(
                UUID.randomUUID(), caseId, from, to, actor != null ? actor : "SYSTEM",
                role != null ? role : "CITIZEN", comments
        );
        historyRepository.save(h);
    }

    private void recordAudit(UUID incidentId, String action, String actor, String details) {
        OperationalAuditEvent event = new OperationalAuditEvent(
                UUID.randomUUID(), incidentId, "RESCUE_CASES", action,
                actor != null ? actor : "SYSTEM", "OPERATIONS",
                "RescueCase", null, details, "127.0.0.1"
        );
        auditRepository.save(event);
    }
}
