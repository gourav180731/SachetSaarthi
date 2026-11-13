package in.sachetsaarthi.resources.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "resource_requirement_estimates")
public class ResourceRequirementEstimate {

    @Id
    private UUID id;

    @Column(name = "incident_id", nullable = false)
    private UUID incidentId;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @Column(name = "estimated_requirement", nullable = false)
    private int estimatedRequirement;

    @Column(name = "verified_available", nullable = false)
    private int verifiedAvailable;

    @Column(name = "gap_quantity", nullable = false)
    private int gapQuantity;

    @Column(name = "calculation_method", nullable = false, length = 128)
    private String calculationMethod;

    @Column(columnDefinition = "TEXT")
    private String assumptions;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public ResourceRequirementEstimate() {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
    }

    public ResourceRequirementEstimate(UUID id, UUID incidentId, UUID categoryId, int estimatedRequirement,
                                       int verifiedAvailable, int gapQuantity, String calculationMethod,
                                       String assumptions, String approvedBy, Instant approvedAt) {
        this.id = id != null ? id : UUID.randomUUID();
        this.incidentId = incidentId;
        this.categoryId = categoryId;
        this.estimatedRequirement = estimatedRequirement;
        this.verifiedAvailable = verifiedAvailable;
        this.gapQuantity = gapQuantity;
        this.calculationMethod = calculationMethod;
        this.assumptions = assumptions;
        this.approvedBy = approvedBy;
        this.approvedAt = approvedAt;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }

    public int getEstimatedRequirement() { return estimatedRequirement; }
    public void setEstimatedRequirement(int estimatedRequirement) { this.estimatedRequirement = estimatedRequirement; }

    public int getVerifiedAvailable() { return verifiedAvailable; }
    public void setVerifiedAvailable(int verifiedAvailable) { this.verifiedAvailable = verifiedAvailable; }

    public int getGapQuantity() { return gapQuantity; }
    public void setGapQuantity(int gapQuantity) { this.gapQuantity = gapQuantity; }

    public String getCalculationMethod() { return calculationMethod; }
    public void setCalculationMethod(String calculationMethod) { this.calculationMethod = calculationMethod; }

    public String getAssumptions() { return assumptions; }
    public void setAssumptions(String assumptions) { this.assumptions = assumptions; }

    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }

    public Instant getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Instant approvedAt) { this.approvedAt = approvedAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
