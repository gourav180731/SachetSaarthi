package in.sachetsaarthi.outcomes.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "offline_sync_records")
public class OfflineSyncRecord {

    @Id
    private UUID id;

    @Column(name = "client_device_id", nullable = false)
    private String clientDeviceId;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String idempotencyKey;

    @Column(name = "entity_type", nullable = false)
    private String entityType; // DISTRESS_CASE, SUPPORT_TICKET, CITIZEN_FEEDBACK

    @Column(name = "client_created_at", nullable = false)
    private Instant clientCreatedAt;

    @Column(name = "server_received_at", nullable = false)
    private Instant serverReceivedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", nullable = false)
    private SyncStatus syncStatus;

    @Column(name = "server_assigned_id")
    private UUID serverAssignedId;

    @Column(name = "error_details", columnDefinition = "TEXT")
    private String errorDetails;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public OfflineSyncRecord() {
    }

    public OfflineSyncRecord(UUID id, String clientDeviceId, String idempotencyKey,
                             String entityType, Instant clientCreatedAt, SyncStatus syncStatus,
                             UUID serverAssignedId, String errorDetails) {
        this.id = id != null ? id : UUID.randomUUID();
        this.clientDeviceId = clientDeviceId;
        this.idempotencyKey = idempotencyKey;
        this.entityType = entityType;
        this.clientCreatedAt = clientCreatedAt != null ? clientCreatedAt : Instant.now();
        this.serverReceivedAt = Instant.now();
        this.syncStatus = syncStatus;
        this.serverAssignedId = serverAssignedId;
        this.errorDetails = errorDetails;
        this.createdAt = Instant.now();
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getClientDeviceId() { return clientDeviceId; }
    public void setClientDeviceId(String clientDeviceId) { this.clientDeviceId = clientDeviceId; }

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }

    public Instant getClientCreatedAt() { return clientCreatedAt; }
    public void setClientCreatedAt(Instant clientCreatedAt) { this.clientCreatedAt = clientCreatedAt; }

    public Instant getServerReceivedAt() { return serverReceivedAt; }
    public void setServerReceivedAt(Instant serverReceivedAt) { this.serverReceivedAt = serverReceivedAt; }

    public SyncStatus getSyncStatus() { return syncStatus; }
    public void setSyncStatus(SyncStatus syncStatus) { this.syncStatus = syncStatus; }

    public UUID getServerAssignedId() { return serverAssignedId; }
    public void setServerAssignedId(UUID serverAssignedId) { this.serverAssignedId = serverAssignedId; }

    public String getErrorDetails() { return errorDetails; }
    public void setErrorDetails(String errorDetails) { this.errorDetails = errorDetails; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
