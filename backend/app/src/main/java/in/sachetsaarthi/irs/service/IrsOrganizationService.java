package in.sachetsaarthi.irs.service;

import in.sachetsaarthi.irs.domain.*;
import in.sachetsaarthi.irs.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class IrsOrganizationService {

    private final AdministrativeUnitRepository adminUnitRepository;
    private final IrsRoleDefinitionRepository roleDefinitionRepository;
    private final IrsPersonnelRepository personnelRepository;
    private final IncidentIrsAssignmentRepository assignmentRepository;
    private final OperationalAuditEventRepository auditRepository;

    public IrsOrganizationService(AdministrativeUnitRepository adminUnitRepository,
                                  IrsRoleDefinitionRepository roleDefinitionRepository,
                                  IrsPersonnelRepository personnelRepository,
                                  IncidentIrsAssignmentRepository assignmentRepository,
                                  OperationalAuditEventRepository auditRepository) {
        this.adminUnitRepository = adminUnitRepository;
        this.roleDefinitionRepository = roleDefinitionRepository;
        this.personnelRepository = personnelRepository;
        this.assignmentRepository = assignmentRepository;
        this.auditRepository = auditRepository;
    }

    // Administrative Units
    @Transactional
    public AdministrativeUnit createAdministrativeUnit(AdministrativeUnit unit, String actor) {
        if (unit.getId() == null) {
            unit.setId(UUID.randomUUID());
        }
        unit.setCreatedAt(Instant.now());
        unit.setUpdatedAt(Instant.now());
        AdministrativeUnit saved = adminUnitRepository.save(unit);

        recordAudit(null, "ADMIN_UNIT_CREATED", actor,
                "Administrative unit created: " + saved.getName() + " (" + saved.getUnitLevel() + ")");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<AdministrativeUnit> listAdministrativeUnits() {
        return adminUnitRepository.findAll();
    }

    // Personnel
    @Transactional
    public IrsPersonnel registerPersonnel(IrsPersonnel personnel, String actor) {
        if (personnel.getId() == null) {
            personnel.setId(UUID.randomUUID());
        }
        personnel.setCreatedAt(Instant.now());
        IrsPersonnel saved = personnelRepository.save(personnel);

        recordAudit(null, "PERSONNEL_REGISTERED", actor,
                "Registered personnel: " + saved.getFullName() + " (" + saved.getAgencyOrDepartment() + ")");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<IrsPersonnel> listPersonnel() {
        return personnelRepository.findAll();
    }

    // Roles
    @Transactional(readOnly = true)
    public List<IrsRoleDefinition> listActiveRoles() {
        return roleDefinitionRepository.findByActiveOrderByDisplayOrderAsc(true);
    }

    // Incident IRS Assignments
    @Transactional
    public IncidentIrsAssignment assignPersonnelToRole(UUID incidentId, UUID roleDefinitionId,
                                                       UUID personnelId, AssignmentType assignmentType,
                                                       String appointedBy, String notes, String actor) {
        // Deactivate existing active assignment for this specific role in this incident if applicable
        List<IncidentIrsAssignment> existing = assignmentRepository.findByIncidentIdAndActive(incidentId, true);
        for (IncidentIrsAssignment a : existing) {
            if (a.getRoleDefinitionId().equals(roleDefinitionId)) {
                a.setActive(false);
                assignmentRepository.save(a);
            }
        }

        IncidentIrsAssignment assignment = new IncidentIrsAssignment(
                UUID.randomUUID(), incidentId, roleDefinitionId, personnelId,
                assignmentType, appointedBy, Instant.now(), null, true, notes
        );
        IncidentIrsAssignment saved = assignmentRepository.save(assignment);

        recordAudit(incidentId, "IRS_ROLE_ASSIGNED", actor,
                "Assigned role ID " + roleDefinitionId + " to personnel ID " + personnelId + " (Type: " + assignmentType + ")");
        return saved;
    }

    @Transactional
    public void revokeAssignment(UUID assignmentId, String reason, String actor) {
        IncidentIrsAssignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found: " + assignmentId));

        assignment.setActive(false);
        assignmentRepository.save(assignment);

        recordAudit(assignment.getIncidentId(), "IRS_ROLE_REVOKED", actor,
                "Revoked role assignment ID " + assignmentId + ". Reason: " + reason);
    }

    @Transactional(readOnly = true)
    public List<IncidentIrsAssignment> getIncidentAssignments(UUID incidentId) {
        return assignmentRepository.findByIncidentId(incidentId);
    }

    @Transactional(readOnly = true)
    public List<IncidentIrsAssignment> getActiveIncidentAssignments(UUID incidentId) {
        return assignmentRepository.findByIncidentIdAndActive(incidentId, true);
    }

    @Transactional(readOnly = true)
    public List<OperationalAuditEvent> getAuditTrail(UUID incidentId) {
        if (incidentId != null) {
            return auditRepository.findByIncidentIdOrderByRecordedAtDesc(incidentId);
        }
        return auditRepository.findTop100ByOrderByRecordedAtDesc();
    }

    private void recordAudit(UUID incidentId, String action, String actor, String details) {
        OperationalAuditEvent event = new OperationalAuditEvent(
                UUID.randomUUID(), incidentId, "IRS_ORG", action,
                actor != null ? actor : "SYSTEM", "ADMIN",
                "Assignment", null, details, "127.0.0.1"
        );
        auditRepository.save(event);
    }
}
