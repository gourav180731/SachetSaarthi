package in.sachetsaarthi.incidentknowledge.service;

import in.sachetsaarthi.incidentknowledge.domain.*;
import in.sachetsaarthi.incidentknowledge.repository.FieldReportRepository;
import in.sachetsaarthi.incidentknowledge.repository.IncidentKnowledgeRecordRepository;
import in.sachetsaarthi.irs.domain.OperationalAuditEvent;
import in.sachetsaarthi.irs.repository.OperationalAuditEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class IncidentKnowledgeService {

    private final IncidentKnowledgeRecordRepository knowledgeRepository;
    private final FieldReportRepository fieldReportRepository;
    private final OperationalAuditEventRepository auditRepository;

    public IncidentKnowledgeService(IncidentKnowledgeRecordRepository knowledgeRepository,
                                  FieldReportRepository fieldReportRepository,
                                  OperationalAuditEventRepository auditRepository) {
        this.knowledgeRepository = knowledgeRepository;
        this.fieldReportRepository = fieldReportRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public IncidentKnowledgeRecord createKnowledge(UUID incidentId, String title,
                                                   IncidentKnowledgeType type, String summary,
                                                   String instructions, String geographicScope,
                                                   Double lat, Double lon, Double radiusMeters,
                                                   String sourceOrg, String verifiedBy,
                                                   Instant validFrom, Instant validUntil, boolean approved) {
        IncidentKnowledgeRecord record = new IncidentKnowledgeRecord(
                UUID.randomUUID(), incidentId, title, type, summary, instructions,
                geographicScope, lat, lon, radiusMeters, sourceOrg, Instant.now(),
                verifiedBy, validFrom, validUntil, approved
        );
        IncidentKnowledgeRecord saved = knowledgeRepository.save(record);

        recordAudit(incidentId, "INCIDENT_KNOWLEDGE_CREATED", verifiedBy,
                "Created knowledge [" + type + "]: " + title + " (Approved: " + approved + ")");
        return saved;
    }

    @Transactional
    public IncidentKnowledgeRecord withdrawKnowledge(UUID id, String reason, String actor) {
        IncidentKnowledgeRecord record = knowledgeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Knowledge record not found: " + id));

        record.setWithdrawn(true);
        record.setWithdrawalReason(reason);
        record.setUpdatedAt(Instant.now());

        IncidentKnowledgeRecord saved = knowledgeRepository.save(record);
        recordAudit(record.getIncidentId(), "INCIDENT_KNOWLEDGE_WITHDRAWN", actor,
                "Withdrew knowledge: " + record.getTitle() + " (Reason: " + reason + ")");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<IncidentKnowledgeRecord> getActiveKnowledgeForIncident(UUID incidentId) {
        return knowledgeRepository.findActiveKnowledgeForIncident(incidentId, Instant.now());
    }

    @Transactional(readOnly = true)
    public List<IncidentKnowledgeRecord> getAllActiveKnowledge() {
        return knowledgeRepository.findAllActiveKnowledge(Instant.now());
    }

    @Transactional(readOnly = true)
    public List<IncidentKnowledgeRecord> listAllKnowledge(UUID incidentId) {
        if (incidentId != null) {
            return knowledgeRepository.findByIncidentId(incidentId);
        }
        return knowledgeRepository.findAll();
    }

    @Transactional
    public FieldReport submitFieldReport(UUID incidentId, String reporterName, String role,
                                         String phone, FieldReportType type, String locationText,
                                         Double lat, Double lon, String observations) {
        FieldReport report = new FieldReport(
                UUID.randomUUID(), incidentId, reporterName, role, phone, type, locationText, lat, lon, observations
        );
        FieldReport saved = fieldReportRepository.save(report);

        recordAudit(incidentId, "FIELD_REPORT_SUBMITTED", reporterName,
                "Submitted field report [" + type + "] at " + locationText);
        return saved;
    }

    @Transactional
    public FieldReport verifyFieldReport(UUID reportId, String verifiedBy, String notes, boolean promoteToKnowledge) {
        FieldReport report = fieldReportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Field report not found: " + reportId));

        report.setStatus(FieldReportStatus.VERIFIED);
        report.setVerifiedBy(verifiedBy);
        report.setVerifiedAt(Instant.now());
        report.setVerificationNotes(notes);

        if (promoteToKnowledge) {
            // Map report type to knowledge type
            IncidentKnowledgeType kType = switch (report.getReportType()) {
                case ROAD_BLOCKAGE -> IncidentKnowledgeType.ROAD_STATUS;
                case SHELTER_OCCUPANCY -> IncidentKnowledgeType.SHELTER_UPDATE;
                case WATER_LEVEL -> IncidentKnowledgeType.WATERLOGGING;
                default -> IncidentKnowledgeType.FACILITY_STATUS;
            };

            IncidentKnowledgeRecord kRecord = new IncidentKnowledgeRecord(
                    UUID.randomUUID(),
                    report.getIncidentId(),
                    "Verified Field Intelligence: " + report.getLocationText(),
                    kType,
                    report.getObservations(),
                    notes,
                    report.getLocationText(),
                    report.getLatitude(),
                    report.getLongitude(),
                    3000.0,
                    "Field Personnel (" + report.getReporterRole() + ")",
                    report.getCreatedAt(),
                    verifiedBy,
                    Instant.now(),
                    Instant.now().plusSeconds(86400 * 2), // 48 hour operational validity
                    true
            );
            IncidentKnowledgeRecord savedK = knowledgeRepository.save(kRecord);
            report.setPromotedToKnowledgeId(savedK.getId());
        }

        FieldReport saved = fieldReportRepository.save(report);
        recordAudit(report.getIncidentId(), "FIELD_REPORT_VERIFIED", verifiedBy,
                "Verified report: " + report.getId() + " (Promoted: " + promoteToKnowledge + ")");
        return saved;
    }

    @Transactional
    public FieldReport rejectFieldReport(UUID reportId, String verifiedBy, String notes) {
        FieldReport report = fieldReportRepository.findById(reportId)
                .orElseThrow(() -> new IllegalArgumentException("Field report not found: " + reportId));

        report.setStatus(FieldReportStatus.REJECTED);
        report.setVerifiedBy(verifiedBy);
        report.setVerifiedAt(Instant.now());
        report.setVerificationNotes(notes);

        FieldReport saved = fieldReportRepository.save(report);
        recordAudit(report.getIncidentId(), "FIELD_REPORT_REJECTED", verifiedBy,
                "Rejected field report: " + report.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public List<FieldReport> listFieldReports(UUID incidentId, FieldReportStatus status) {
        if (incidentId != null && status != null) {
            return fieldReportRepository.findByIncidentIdAndStatus(incidentId, status);
        }
        if (incidentId != null) {
            return fieldReportRepository.findByIncidentId(incidentId);
        }
        if (status != null) {
            return fieldReportRepository.findByStatus(status);
        }
        return fieldReportRepository.findTop50ByOrderByCreatedAtDesc();
    }

    private void recordAudit(UUID incidentId, String action, String actor, String details) {
        OperationalAuditEvent event = new OperationalAuditEvent(
                UUID.randomUUID(), incidentId, "SITUATION_UNIT", action,
                actor != null ? actor : "SYSTEM", "SITUATION_UNIT_LEADER",
                "IncidentKnowledgeRecord", null, details, "127.0.0.1"
        );
        auditRepository.save(event);
    }
}
