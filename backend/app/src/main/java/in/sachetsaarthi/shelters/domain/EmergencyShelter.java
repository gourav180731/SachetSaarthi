package in.sachetsaarthi.shelters.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "emergency_shelters")
public class EmergencyShelter {

    @Id
    private UUID id;

    @Column(name = "shelter_code", nullable = false, unique = true, length = 64)
    private String shelterCode;

    @Column(nullable = false)
    private String name;

    @Column(name = "administrative_unit_id")
    private UUID administrativeUnitId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "designated_capacity", nullable = false)
    private int designatedCapacity;

    @Column(name = "current_occupancy", nullable = false)
    private int currentOccupancy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ShelterStatus status;

    @Column(name = "responsible_department", nullable = false, length = 128)
    private String responsibleDepartment;

    @Column(name = "contact_person", nullable = false)
    private String contactPerson;

    @Column(name = "contact_phone", nullable = false, length = 32)
    private String contactPhone;

    @Column(name = "has_drinking_water", nullable = false)
    private boolean hasDrinkingWater;

    @Column(name = "has_food_supply", nullable = false)
    private boolean hasFoodSupply;

    @Column(name = "has_sanitation", nullable = false)
    private boolean hasSanitation;

    @Column(name = "has_medical_support", nullable = false)
    private boolean hasMedicalSupport;

    @Column(name = "has_electricity", nullable = false)
    private boolean hasElectricity;

    @Column(name = "has_special_needs_care", nullable = false)
    private boolean hasSpecialNeedsCare;

    @Column(name = "is_accessible_for_disabled", nullable = false)
    private boolean accessibleForDisabled;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "verified_by")
    private String verifiedBy;

    @Column(name = "verification_source")
    private String verificationSource;

    @Column(name = "is_demonstration", nullable = false)
    private boolean isDemonstration;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public EmergencyShelter() {
        this.id = UUID.randomUUID();
        this.status = ShelterStatus.PLANNED;
        this.currentOccupancy = 0;
        this.isDemonstration = false;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public EmergencyShelter(UUID id, String shelterCode, String name, UUID administrativeUnitId,
                            String address, Double latitude, Double longitude, int designatedCapacity,
                            int currentOccupancy, ShelterStatus status, String responsibleDepartment,
                            String contactPerson, String contactPhone, boolean hasDrinkingWater,
                            boolean hasFoodSupply, boolean hasSanitation, boolean hasMedicalSupport,
                            boolean hasElectricity, boolean hasSpecialNeedsCare, boolean accessibleForDisabled,
                            String notes, String verifiedBy, String verificationSource, boolean isDemonstration) {
        this.id = id != null ? id : UUID.randomUUID();
        this.shelterCode = shelterCode;
        this.name = name;
        this.administrativeUnitId = administrativeUnitId;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.designatedCapacity = designatedCapacity;
        this.currentOccupancy = currentOccupancy;
        this.status = status != null ? status : ShelterStatus.PLANNED;
        this.responsibleDepartment = responsibleDepartment;
        this.contactPerson = contactPerson;
        this.contactPhone = contactPhone;
        this.hasDrinkingWater = hasDrinkingWater;
        this.hasFoodSupply = hasFoodSupply;
        this.hasSanitation = hasSanitation;
        this.hasMedicalSupport = hasMedicalSupport;
        this.hasElectricity = hasElectricity;
        this.hasSpecialNeedsCare = hasSpecialNeedsCare;
        this.accessibleForDisabled = accessibleForDisabled;
        this.notes = notes;
        this.lastVerifiedAt = Instant.now();
        this.verifiedBy = verifiedBy;
        this.verificationSource = verificationSource;
        this.isDemonstration = isDemonstration;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public int getAvailableCapacity() {
        return Math.max(0, designatedCapacity - currentOccupancy);
    }

    public double getOccupancyPercentage() {
        if (designatedCapacity <= 0) return 0.0;
        return (double) currentOccupancy / designatedCapacity * 100.0;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getShelterCode() { return shelterCode; }
    public void setShelterCode(String shelterCode) { this.shelterCode = shelterCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public UUID getAdministrativeUnitId() { return administrativeUnitId; }
    public void setAdministrativeUnitId(UUID administrativeUnitId) { this.administrativeUnitId = administrativeUnitId; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public int getDesignatedCapacity() { return designatedCapacity; }
    public void setDesignatedCapacity(int designatedCapacity) { this.designatedCapacity = designatedCapacity; }

    public int getCurrentOccupancy() { return currentOccupancy; }
    public void setCurrentOccupancy(int currentOccupancy) { this.currentOccupancy = currentOccupancy; }

    public ShelterStatus getStatus() { return status; }
    public void setStatus(ShelterStatus status) { this.status = status; }

    public String getResponsibleDepartment() { return responsibleDepartment; }
    public void setResponsibleDepartment(String responsibleDepartment) { this.responsibleDepartment = responsibleDepartment; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public boolean isHasDrinkingWater() { return hasDrinkingWater; }
    public void setHasDrinkingWater(boolean hasDrinkingWater) { this.hasDrinkingWater = hasDrinkingWater; }

    public boolean isHasFoodSupply() { return hasFoodSupply; }
    public void setHasFoodSupply(boolean hasFoodSupply) { this.hasFoodSupply = hasFoodSupply; }

    public boolean isHasSanitation() { return hasSanitation; }
    public void setHasSanitation(boolean hasSanitation) { this.hasSanitation = hasSanitation; }

    public boolean isHasMedicalSupport() { return hasMedicalSupport; }
    public void setHasMedicalSupport(boolean hasMedicalSupport) { this.hasMedicalSupport = hasMedicalSupport; }

    public boolean isHasElectricity() { return hasElectricity; }
    public void setHasElectricity(boolean hasElectricity) { this.hasElectricity = hasElectricity; }

    public boolean isHasSpecialNeedsCare() { return hasSpecialNeedsCare; }
    public void setHasSpecialNeedsCare(boolean hasSpecialNeedsCare) { this.hasSpecialNeedsCare = hasSpecialNeedsCare; }

    public boolean isAccessibleForDisabled() { return accessibleForDisabled; }
    public void setAccessibleForDisabled(boolean accessibleForDisabled) { this.accessibleForDisabled = accessibleForDisabled; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(Instant lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public String getVerificationSource() { return verificationSource; }
    public void setVerificationSource(String verificationSource) { this.verificationSource = verificationSource; }

    public boolean isDemonstration() { return isDemonstration; }
    public void setDemonstration(boolean demonstration) { isDemonstration = demonstration; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
