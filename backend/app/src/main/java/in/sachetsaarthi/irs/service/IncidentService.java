package in.sachetsaarthi.irs.service;

import in.sachetsaarthi.irs.domain.*;
import in.sachetsaarthi.irs.repository.IncidentRepository;
import in.sachetsaarthi.irs.repository.OperationalAuditEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final OperationalAuditEventRepository auditRepository;

    public IncidentService(IncidentRepository incidentRepository,
                           OperationalAuditEventRepository auditRepository) {
        this.incidentRepository = incidentRepository;
        this.auditRepository = auditRepository;
    }

    @Transactional
    public Incident createIncident(Incident incident, String actorName) {
        if (incident.getId() == null) {
            incident.setId(UUID.randomUUID());
        }
        if (incident.getIncidentNumber() == null || incident.getIncidentNumber().isBlank()) {
            incident.setIncidentNumber("INC-" + System.currentTimeMillis() / 1000);
        }
        incident.setCreatedAt(Instant.now());
        incident.setUpdatedAt(Instant.now());
        Incident saved = incidentRepository.save(incident);

        recordAudit(saved.getId(), "INCIDENT_CREATED", actorName,
                "Incident created: " + saved.getTitle() + " (" + saved.getIncidentNumber() + ")");
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Incident> getIncident(UUID id) {
        return incidentRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Incident> getIncidentByNumber(String number) {
        return incidentRepository.findByIncidentNumber(number);
    }

    @Transactional(readOnly = true)
    public List<Incident> listAllIncidents() {
        return incidentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Incident> listActiveIncidents() {
        return incidentRepository.findByStatus(IncidentStatus.ACTIVE);
    }

    @Transactional
    public Incident updateIncident(UUID id, Incident updated, String actorName) {
        Incident existing = incidentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found: " + id));

        existing.setTitle(updated.getTitle());
        existing.setSeverity(updated.getSeverity());
        existing.setStatus(updated.getStatus());
        existing.setDescription(updated.getDescription());
        existing.setIncidentCommanderName(updated.getIncidentCommanderName());
        existing.setLatitude(updated.getLatitude());
        existing.setLongitude(updated.getLongitude());
        existing.setRadiusKm(updated.getRadiusKm());
        existing.setUpdatedAt(Instant.now());

        Incident saved = incidentRepository.save(existing);
        recordAudit(id, "INCIDENT_UPDATED", actorName, "Incident details updated by " + actorName);
        return saved;
    }

    @Transactional
    public Incident activateIrt(UUID id, String incidentCommanderName, String actorName) {
        Incident existing = incidentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found: " + id));

        existing.setIrtActivated(true);
        existing.setIrtActivationTime(Instant.now());
        if (incidentCommanderName != null && !incidentCommanderName.isBlank()) {
            existing.setIncidentCommanderName(incidentCommanderName);
        }
        existing.setUpdatedAt(Instant.now());

        Incident saved = incidentRepository.save(existing);
        recordAudit(id, "IRT_ACTIVATED", actorName,
                "Incident Response Team activated. Incident Commander: " + existing.getIncidentCommanderName());
        return saved;
    }

    @Transactional
    public Incident closeIncident(UUID id, String actorName, String reason) {
        Incident existing = incidentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found: " + id));

        existing.setStatus(IncidentStatus.CLOSED);
        existing.setIrtActivated(false);
        existing.setUpdatedAt(Instant.now());

        Incident saved = incidentRepository.save(existing);
        recordAudit(id, "INCIDENT_CLOSED", actorName, "Incident closed. Reason: " + reason);
        return saved;
    }

    private void recordAudit(UUID incidentId, String action, String actor, String details) {
        OperationalAuditEvent event = new OperationalAuditEvent(
                UUID.randomUUID(), incidentId, "INCIDENTS", action,
                actor != null ? actor : "SYSTEM", "OPERATIONS",
                "Incident", incidentId != null ? incidentId.toString() : null,
                details, "127.0.0.1"
        );
        auditRepository.save(event);
    }
}
