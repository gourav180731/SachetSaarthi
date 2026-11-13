package in.sachetsaarthi.resources.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "emergency_resources")
public class EmergencyResource {

    @Id
    private UUID id;

    @Column(name = "incident_id")
    private UUID incidentId;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @Column(name = "resource_name", nullable = false)
    private String resourceName;

    @Enumerated(EnumType.STRING)
    @Column(name = "resource_type", nullable = false, length = 32)
    private ResourceType resourceType;

    @Column(name = "total_quantity", nullable = false)
    private int totalQuantity;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    @Column(name = "dispatched_quantity", nullable = false)
    private int dispatchedQuantity;

    @Column(name = "deployed_quantity", nullable = false)
    private int deployedQuantity;

    @Column(name = "unit_of_measure", nullable = false, length = 32)
    private String unitOfMeasure;

    @Column(name = "location_name", nullable = false)
    private String locationName;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column(name = "owning_department", nullable = false, length = 128)
    private String owningDepartment;

    @Column(name = "responsible_officer", nullable = false)
    private String responsibleOfficer;

    @Column(name = "contact_phone", nullable = false, length = 32)
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "condition_status", nullable = false, length = 32)
    private ResourceCondition conditionStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "availability_status", nullable = false, length = 32)
    private ResourceAvailabilityStatus availabilityStatus;

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "verified_by")
    private String verifiedBy;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_demonstration", nullable = false)
    private boolean isDemonstration;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public EmergencyResource() {
        this.id = UUID.randomUUID();
        this.resourceType = ResourceType.ASSET;
        this.reservedQuantity = 0;
        this.dispatchedQuantity = 0;
        this.deployedQuantity = 0;
        this.conditionStatus = ResourceCondition.GOOD;
        this.availabilityStatus = ResourceAvailabilityStatus.AVAILABLE;
        this.isDemonstration = false;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public EmergencyResource(UUID id, UUID incidentId, UUID categoryId, String resourceName,
                             ResourceType resourceType, int totalQuantity, int availableQuantity,
                             String unitOfMeasure, String locationName, Double latitude, Double longitude,
                             String owningDepartment, String responsibleOfficer, String contactPhone,
                             ResourceCondition conditionStatus, String verifiedBy, String notes, boolean isDemonstration) {
        this.id = id != null ? id : UUID.randomUUID();
        this.incidentId = incidentId;
        this.categoryId = categoryId;
        this.resourceName = resourceName;
        this.resourceType = resourceType != null ? resourceType : ResourceType.ASSET;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = 0;
        this.dispatchedQuantity = 0;
        this.deployedQuantity = 0;
        this.unitOfMeasure = unitOfMeasure;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.owningDepartment = owningDepartment;
        this.responsibleOfficer = responsibleOfficer;
        this.contactPhone = contactPhone;
        this.conditionStatus = conditionStatus != null ? conditionStatus : ResourceCondition.GOOD;
        this.availabilityStatus = ResourceAvailabilityStatus.AVAILABLE;
        this.lastVerifiedAt = Instant.now();
        this.verifiedBy = verifiedBy;
        this.notes = notes;
        this.isDemonstration = isDemonstration;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }

    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }

    public ResourceType getResourceType() { return resourceType; }
    public void setResourceType(ResourceType resourceType) { this.resourceType = resourceType; }

    public int getTotalQuantity() { return totalQuantity; }
    public void setTotalQuantity(int totalQuantity) { this.totalQuantity = totalQuantity; }

    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }

    public int getReservedQuantity() { return reservedQuantity; }
    public void setReservedQuantity(int reservedQuantity) { this.reservedQuantity = reservedQuantity; }

    public int getDispatchedQuantity() { return dispatchedQuantity; }
    public void setDispatchedQuantity(int dispatchedQuantity) { this.dispatchedQuantity = dispatchedQuantity; }

    public int getDeployedQuantity() { return deployedQuantity; }
    public void setDeployedQuantity(int deployedQuantity) { this.deployedQuantity = deployedQuantity; }

    public String getUnitOfMeasure() { return unitOfMeasure; }
    public void setUnitOfMeasure(String unitOfMeasure) { this.unitOfMeasure = unitOfMeasure; }

    public String getLocationName() { return locationName; }
    public void setLocationName(String locationName) { this.locationName = locationName; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getOwningDepartment() { return owningDepartment; }
    public void setOwningDepartment(String owningDepartment) { this.owningDepartment = owningDepartment; }

    public String getResponsibleOfficer() { return responsibleOfficer; }
    public void setResponsibleOfficer(String responsibleOfficer) { this.responsibleOfficer = responsibleOfficer; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public ResourceCondition getConditionStatus() { return conditionStatus; }
    public void setConditionStatus(ResourceCondition conditionStatus) { this.conditionStatus = conditionStatus; }

    public ResourceAvailabilityStatus getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(ResourceAvailabilityStatus availabilityStatus) { this.availabilityStatus = availabilityStatus; }

    public Instant getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(Instant lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isDemonstration() { return isDemonstration; }
    public void setDemonstration(boolean demonstration) { isDemonstration = demonstration; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
