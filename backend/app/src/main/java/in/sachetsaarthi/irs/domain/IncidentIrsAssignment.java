package in.sachetsaarthi.irs.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "incident_irs_assignments")
public class IncidentIrsAssignment {

    @Id
    private UUID id;

    @Column(name = "incident_id", nullable = false)
    private UUID incidentId;

    @Column(name = "role_definition_id", nullable = false)
    private UUID roleDefinitionId;

    @Column(name = "personnel_id", nullable = false)
    private UUID personnelId;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_type", nullable = false, length = 32)
    private AssignmentType assignmentType;

    @Column(name = "appointed_by", nullable = false)
    private String appointedBy;

    @Column(name = "appointed_at", nullable = false)
    private Instant appointedAt;

    @Column(name = "valid_until")
    private Instant validUntil;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(length = 512)
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public IncidentIrsAssignment() {
        this.id = UUID.randomUUID();
        this.assignmentType = AssignmentType.OFFICIAL_DESIGNATION;
        this.appointedAt = Instant.now();
        this.active = true;
        this.createdAt = Instant.now();
    }

    public IncidentIrsAssignment(UUID id, UUID incidentId, UUID roleDefinitionId, UUID personnelId,
                                 AssignmentType assignmentType, String appointedBy, Instant appointedAt,
                                 Instant validUntil, boolean active, String notes) {
        this.id = id != null ? id : UUID.randomUUID();
        this.incidentId = incidentId;
        this.roleDefinitionId = roleDefinitionId;
        this.personnelId = personnelId;
        this.assignmentType = assignmentType != null ? assignmentType : AssignmentType.OFFICIAL_DESIGNATION;
        this.appointedBy = appointedBy;
        this.appointedAt = appointedAt != null ? appointedAt : Instant.now();
        this.validUntil = validUntil;
        this.active = active;
        this.notes = notes;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public UUID getRoleDefinitionId() { return roleDefinitionId; }
    public void setRoleDefinitionId(UUID roleDefinitionId) { this.roleDefinitionId = roleDefinitionId; }

    public UUID getPersonnelId() { return personnelId; }
    public void setPersonnelId(UUID personnelId) { this.personnelId = personnelId; }

    public AssignmentType getAssignmentType() { return assignmentType; }
    public void setAssignmentType(AssignmentType assignmentType) { this.assignmentType = assignmentType; }

    public String getAppointedBy() { return appointedBy; }
    public void setAppointedBy(String appointedBy) { this.appointedBy = appointedBy; }

    public Instant getAppointedAt() { return appointedAt; }
    public void setAppointedAt(Instant appointedAt) { this.appointedAt = appointedAt; }

    public Instant getValidUntil() { return validUntil; }
    public void setValidUntil(Instant validUntil) { this.validUntil = validUntil; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
