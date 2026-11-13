package in.sachetsaarthi.safety.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "safety_audit_logs")
public class SafetyAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Column(name = "emergency_category", nullable = false, length = 50)
    private String emergencyCategory;

    @Column(name = "risk_level", nullable = false, length = 50)
    private String riskLevel;

    @Column(name = "approved", nullable = false)
    private boolean approved;

    @Column(name = "violations", length = 500)
    private String violations;

    @Column(name = "violation_reasons", columnDefinition = "TEXT")
    private String violationReasons;

    @Column(name = "escalation_triggered", nullable = false)
    private boolean escalationTriggered;

    @Column(name = "escalation_target", length = 100)
    private String escalationTarget;

    @Column(name = "latency_ms")
    private Long latencyMs;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public SafetyAuditLog() {
        this.createdAt = OffsetDateTime.now();
    }

    public SafetyAuditLog(UUID conversationId, String emergencyCategory, String riskLevel,
                          boolean approved, String violations, String violationReasons,
                          boolean escalationTriggered, String escalationTarget, Long latencyMs) {
        this.conversationId = conversationId;
        this.emergencyCategory = emergencyCategory;
        this.riskLevel = riskLevel;
        this.approved = approved;
        this.violations = violations;
        this.violationReasons = violationReasons;
        this.escalationTriggered = escalationTriggered;
        this.escalationTarget = escalationTarget;
        this.latencyMs = latencyMs;
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public UUID getConversationId() { return conversationId; }
    public String getEmergencyCategory() { return emergencyCategory; }
    public String getRiskLevel() { return riskLevel; }
    public boolean isApproved() { return approved; }
    public String getViolations() { return violations; }
    public String getViolationReasons() { return violationReasons; }
    public boolean isEscalationTriggered() { return escalationTriggered; }
    public String getEscalationTarget() { return escalationTarget; }
    public Long getLatencyMs() { return latencyMs; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
