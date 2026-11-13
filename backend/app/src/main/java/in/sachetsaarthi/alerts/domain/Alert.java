package in.sachetsaarthi.alerts.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Normalized, source-agnostic alert representation.
 *
 * <p>Both {@code ManualAlertAdapter} and {@code CapXmlAdapter} produce this model.
 * Downstream services depend only on this entity, never on a specific source type
 * (Rule 3 — see NON_NEGOTIABLE_RULES.md).</p>
 *
 * <p>The original payload (CAP XML or manual JSON) is preserved in
 * {@link #originalPayload} to maintain the distinction between original data and
 * normalized data, and to never silently discard CAP information.</p>
 */
@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /** CAP identifier — unique per sender for duplicate/replay protection. */
    @Column(name = "identifier", nullable = false, length = 255)
    private String identifier;

    @Column(name = "sender", nullable = false, length = 255)
    private String sender;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private AlertStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false, length = 32)
    private MessageType messageType;

    @Column(name = "scope", length = 32)
    private String scope;

    @Column(name = "event", nullable = false, length = 255)
    private String event;

    @Column(name = "category", length = 64)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgency", nullable = false, length = 32)
    private Urgency urgency;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 32)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(name = "certainty", nullable = false, length = 32)
    private Certainty certainty;

    @Column(name = "effective_time", nullable = false)
    private Instant effectiveTime;

    @Column(name = "onset_time")
    private Instant onsetTime;

    @Column(name = "expiry_time", nullable = false)
    private Instant expiryTime;

    @Column(name = "headline", nullable = false, length = 512)
    private String headline;

    @Column(name = "description", nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "instruction", columnDefinition = "text")
    private String instruction;

    @Column(name = "language", nullable = false, length = 16)
    private String language;

    /** Source adapter code for traceability. */
    @Column(name = "source_code", nullable = false, length = 64)
    private String sourceCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 32)
    private AlertSourceType sourceType;

    /** Original CAP XML or manual payload, preserved verbatim. */
    @Column(name = "original_payload", columnDefinition = "text")
    private String originalPayload;

    @Column(name = "validation_status", nullable = false, length = 32)
    private String validationStatus;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "alert", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<AlertArea> areas = new ArrayList<>();

    protected Alert() {
        // JPA
    }

    public Alert(UUID id, String identifier, String sender, Instant sentAt, AlertStatus status,
                 MessageType messageType, String event, Urgency urgency, Severity severity,
                 Certainty certainty, Instant effectiveTime, Instant expiryTime, String headline,
                 String description, String language, AlertSourceType sourceType) {
        this.id = id;
        this.identifier = identifier;
        this.sender = sender;
        this.sentAt = sentAt;
        this.status = status;
        this.messageType = messageType;
        this.event = event;
        this.urgency = urgency;
        this.severity = severity;
        this.certainty = certainty;
        this.effectiveTime = effectiveTime;
        this.expiryTime = expiryTime;
        this.headline = headline;
        this.description = description;
        this.language = language;
        this.sourceType = sourceType;
        this.validationStatus = "VALID";
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** Adds a geographic area and maintains the bidirectional relationship. */
    public void addArea(AlertArea area) {
        area.setAlert(this);
        this.areas.add(area);
    }

    /** Marks the alert as expired if its expiry time has passed and it is currently active. */
    public boolean markExpiredIfNeeded(Instant now) {
        if (status == AlertStatus.ACTIVE && expiryTime != null && now.isAfter(expiryTime)) {
            this.status = AlertStatus.EXPIRED;
            this.updatedAt = now;
            return true;
        }
        return false;
    }

    public void touch() {
        this.updatedAt = Instant.now();
    }

    // --- Getters ---

    public UUID getId() {
        return id;
    }

    public String getIdentifier() {
        return identifier;
    }

    public String getSender() {
        return sender;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public AlertStatus getStatus() {
        return status;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public String getScope() {
        return scope;
    }

    public String getEvent() {
        return event;
    }

    public String getCategory() {
        return category;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public Severity getSeverity() {
        return severity;
    }

    public Certainty getCertainty() {
        return certainty;
    }

    public Instant getEffectiveTime() {
        return effectiveTime;
    }

    public Instant getOnsetTime() {
        return onsetTime;
    }

    public Instant getExpiryTime() {
        return expiryTime;
    }

    public String getHeadline() {
        return headline;
    }

    public String getDescription() {
        return description;
    }

    public String getInstruction() {
        return instruction;
    }

    public String getLanguage() {
        return language;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public AlertSourceType getSourceType() {
        return sourceType;
    }

    public String getOriginalPayload() {
        return originalPayload;
    }

    public String getValidationStatus() {
        return validationStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<AlertArea> getAreas() {
        return areas;
    }

    // --- Setters (for normalization and lifecycle) ---

    public void setScope(String scope) {
        this.scope = scope;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setOnsetTime(Instant onsetTime) {
        this.onsetTime = onsetTime;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public void setOriginalPayload(String originalPayload) {
        this.originalPayload = originalPayload;
    }

    public void setValidationStatus(String validationStatus) {
        this.validationStatus = validationStatus;
    }

    public void setStatus(AlertStatus status) {
        this.status = status;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setSeverity(Severity severity) {
        this.severity = severity;
    }

    public void setUrgency(Urgency urgency) {
        this.urgency = urgency;
    }

    public void setCertainty(Certainty certainty) {
        this.certainty = certainty;
    }

    public void setEffectiveTime(Instant effectiveTime) {
        this.effectiveTime = effectiveTime;
    }

    public void setExpiryTime(Instant expiryTime) {
        this.expiryTime = expiryTime;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }
}
