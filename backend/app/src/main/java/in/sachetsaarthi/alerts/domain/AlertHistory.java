package in.sachetsaarthi.alerts.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Immutable, append-only record of an alert lifecycle transition (docs/alerts/ALERT_LIFECYCLE.md).
 */
@Entity
@Table(name = "alert_history")
public class AlertHistory {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "alert_id", nullable = false, updatable = false)
    private UUID alertId;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_state", length = 32)
    private AlertStatus previousState;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_state", nullable = false, length = 32)
    private AlertStatus newState;

    @Column(name = "actor", nullable = false, length = 255)
    private String actor;

    @Column(name = "reason", length = 512)
    private String reason;

    @Column(name = "changed_at", nullable = false, updatable = false)
    private Instant changedAt;

    protected AlertHistory() {
        // JPA
    }

    public AlertHistory(UUID id, UUID alertId, AlertStatus previousState, AlertStatus newState,
                        String actor, String reason) {
        this.id = id;
        this.alertId = alertId;
        this.previousState = previousState;
        this.newState = newState;
        this.actor = actor;
        this.reason = reason;
        this.changedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getAlertId() {
        return alertId;
    }

    public AlertStatus getPreviousState() {
        return previousState;
    }

    public AlertStatus getNewState() {
        return newState;
    }

    public String getActor() {
        return actor;
    }

    public String getReason() {
        return reason;
    }

    public Instant getChangedAt() {
        return changedAt;
    }
}
