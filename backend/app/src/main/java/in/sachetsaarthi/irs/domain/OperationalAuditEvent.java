package in.sachetsaarthi.irs.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "operational_audit_events")
public class OperationalAuditEvent {

    @Id
    private UUID id;

    @Column(name = "incident_id")
    private UUID incidentId;

    @Column(name = "module_name", nullable = false, length = 64)
    private String moduleName;

    @Column(name = "action_type", nullable = false, length = 64)
    private String actionType;

    @Column(name = "actor_name", nullable = false)
    private String actorName;

    @Column(name = "actor_role", length = 64)
    private String actorRole;

    @Column(name = "target_entity_type", length = 64)
    private String targetEntityType;

    @Column(name = "target_entity_id", length = 64)
    private String targetEntityId;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "client_ip", length = 64)
    private String clientIp;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    public OperationalAuditEvent() {
        this.id = UUID.randomUUID();
        this.recordedAt = Instant.now();
    }

    public OperationalAuditEvent(UUID id, UUID incidentId, String moduleName, String actionType,
                                 String actorName, String actorRole, String targetEntityType,
                                 String targetEntityId, String description, String clientIp) {
        this.id = id != null ? id : UUID.randomUUID();
        this.incidentId = incidentId;
        this.moduleName = moduleName;
        this.actionType = actionType;
        this.actorName = actorName;
        this.actorRole = actorRole;
        this.targetEntityType = targetEntityType;
        this.targetEntityId = targetEntityId;
        this.description = description;
        this.clientIp = clientIp;
        this.recordedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public String getModuleName() { return moduleName; }
    public void setModuleName(String moduleName) { this.moduleName = moduleName; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getActorName() { return actorName; }
    public void setActorName(String actorName) { this.actorName = actorName; }

    public String getActorRole() { return actorRole; }
    public void setActorRole(String actorRole) { this.actorRole = actorRole; }

    public String getTargetEntityType() { return targetEntityType; }
    public void setTargetEntityType(String targetEntityType) { this.targetEntityType = targetEntityType; }

    public String getTargetEntityId() { return targetEntityId; }
    public void setTargetEntityId(String targetEntityId) { this.targetEntityId = targetEntityId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getClientIp() { return clientIp; }
    public void setClientIp(String clientIp) { this.clientIp = clientIp; }

    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }
}
