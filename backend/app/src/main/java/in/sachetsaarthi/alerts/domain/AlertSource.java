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
 * Identity of an alert source (adapter). Preserves source traceability for every alert.
 */
@Entity
@Table(name = "alert_sources")
public class AlertSource {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /** Stable machine identifier, e.g. "manual-adapter", "cap-xml-adapter". */
    @Column(name = "code", nullable = false, unique = true, length = 64)
    private String code;

    @Column(name = "display_name", nullable = false, length = 255)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 32)
    private AlertSourceType sourceType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected AlertSource() {
        // JPA
    }

    public AlertSource(UUID id, String code, String displayName, AlertSourceType sourceType) {
        this.id = id;
        this.code = code;
        this.displayName = displayName;
        this.sourceType = sourceType;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public AlertSourceType getSourceType() {
        return sourceType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
