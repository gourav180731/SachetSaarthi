package in.sachetsaarthi.conversation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing an active or completed multi-turn emergency conversation session.
 */
@Entity
@Table(name = "conversation_sessions")
public class ConversationSession {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "owner_token_hash", nullable = false, length = 64)
    private String ownerTokenHash;

    @Column(name = "linked_alert_id")
    private UUID linkedAlertId;

    @Column(name = "preferred_language", nullable = false, length = 16)
    private String preferredLanguage;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ConversationStatus status;

    @Column(name = "message_count", nullable = false)
    private int messageCount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "last_activity_at", nullable = false)
    private Instant lastActivityAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "metadata", columnDefinition = "text")
    private String metadata;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    public ConversationSession() {
    }

    public ConversationSession(UUID id, String ownerTokenHash, UUID linkedAlertId,
                               String preferredLanguage, Instant now, Duration ttl, String metadata) {
        this.id = id != null ? id : UUID.randomUUID();
        this.ownerTokenHash = ownerTokenHash;
        this.linkedAlertId = linkedAlertId;
        this.preferredLanguage = preferredLanguage != null ? preferredLanguage : "en";
        this.status = ConversationStatus.ACTIVE;
        this.messageCount = 0;
        this.createdAt = now;
        this.updatedAt = now;
        this.lastActivityAt = now;
        this.expiresAt = now.plus(ttl);
        this.metadata = metadata;
    }

    public boolean isExpired(Instant now) {
        return status == ConversationStatus.EXPIRED || now.isAfter(expiresAt);
    }

    public boolean isActive(Instant now) {
        return status == ConversationStatus.ACTIVE && !isExpired(now);
    }

    public void touch(Instant now, Duration ttl) {
        this.lastActivityAt = now;
        this.updatedAt = now;
        this.expiresAt = now.plus(ttl);
    }

    public void incrementMessageCount() {
        this.messageCount++;
    }

    public void close(Instant now) {
        this.status = ConversationStatus.CLOSED;
        this.updatedAt = now;
    }

    public void markExpired(Instant now) {
        this.status = ConversationStatus.EXPIRED;
        this.updatedAt = now;
    }

    // Getters and Setters

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getOwnerTokenHash() {
        return ownerTokenHash;
    }

    public void setOwnerTokenHash(String ownerTokenHash) {
        this.ownerTokenHash = ownerTokenHash;
    }

    public UUID getLinkedAlertId() {
        return linkedAlertId;
    }

    public void setLinkedAlertId(UUID linkedAlertId) {
        this.linkedAlertId = linkedAlertId;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public ConversationStatus getStatus() {
        return status;
    }

    public void setStatus(ConversationStatus status) {
        this.status = status;
    }

    public int getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(int messageCount) {
        this.messageCount = messageCount;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getLastActivityAt() {
        return lastActivityAt;
    }

    public void setLastActivityAt(Instant lastActivityAt) {
        this.lastActivityAt = lastActivityAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }
}
