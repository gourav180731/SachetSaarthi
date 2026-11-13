package in.sachetsaarthi.resources.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "resource_allocations")
public class ResourceAllocation {

    @Id
    private UUID id;

    @Column(name = "resource_id", nullable = false)
    private UUID resourceId;

    @Column(name = "case_id")
    private UUID caseId;

    @Column(name = "incident_id", nullable = false)
    private UUID incidentId;

    @Column(name = "allocated_quantity", nullable = false)
    private int allocatedQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private AllocationStatus status;

    @Column(name = "requested_by", nullable = false)
    private String requestedBy;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "dispatched_at")
    private Instant dispatchedAt;

    @Column(name = "returned_at")
    private Instant returnedAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public ResourceAllocation() {
        this.id = UUID.randomUUID();
        this.status = AllocationStatus.RESERVED;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public ResourceAllocation(UUID id, UUID resourceId, UUID caseId, UUID incidentId,
                              int allocatedQuantity, AllocationStatus status, String requestedBy,
                              String approvedBy, String notes) {
        this.id = id != null ? id : UUID.randomUUID();
        this.resourceId = resourceId;
        this.caseId = caseId;
        this.incidentId = incidentId;
        this.allocatedQuantity = allocatedQuantity;
        this.status = status != null ? status : AllocationStatus.RESERVED;
        this.requestedBy = requestedBy;
        this.approvedBy = approvedBy;
        this.notes = notes;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getResourceId() { return resourceId; }
    public void setResourceId(UUID resourceId) { this.resourceId = resourceId; }

    public UUID getCaseId() { return caseId; }
    public void setCaseId(UUID caseId) { this.caseId = caseId; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public int getAllocatedQuantity() { return allocatedQuantity; }
    public void setAllocatedQuantity(int allocatedQuantity) { this.allocatedQuantity = allocatedQuantity; }

    public AllocationStatus getStatus() { return status; }
    public void setStatus(AllocationStatus status) { this.status = status; }

    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public Instant getDispatchedAt() { return dispatchedAt; }
    public void setDispatchedAt(Instant dispatchedAt) { this.dispatchedAt = dispatchedAt; }

    public Instant getReturnedAt() { return returnedAt; }
    public void setReturnedAt(Instant returnedAt) { this.returnedAt = returnedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
