package in.sachetsaarthi.irs.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "administrative_units")
public class AdministrativeUnit {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit_level", nullable = false, length = 32)
    private AdministrativeUnitLevel unitLevel;

    @Column(name = "parent_id")
    private UUID parentId;

    @Column(name = "state_name", nullable = false, length = 128)
    private String stateName;

    @Column(name = "district_name", length = 128)
    private String districtName;

    @Column(name = "contact_officer")
    private String contactOfficer;

    @Column(name = "contact_phone", length = 32)
    private String contactPhone;

    @Column(name = "contact_email", length = 128)
    private String contactEmail;

    @Column(name = "headquarters_address", length = 512)
    private String headquartersAddress;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public AdministrativeUnit() {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public AdministrativeUnit(UUID id, String name, AdministrativeUnitLevel unitLevel, UUID parentId,
                              String stateName, String districtName, String contactOfficer,
                              String contactPhone, String contactEmail, String headquartersAddress) {
        this.id = id != null ? id : UUID.randomUUID();
        this.name = name;
        this.unitLevel = unitLevel;
        this.parentId = parentId;
        this.stateName = stateName;
        this.districtName = districtName;
        this.contactOfficer = contactOfficer;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.headquartersAddress = headquartersAddress;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public AdministrativeUnitLevel getUnitLevel() { return unitLevel; }
    public void setUnitLevel(AdministrativeUnitLevel unitLevel) { this.unitLevel = unitLevel; }

    public UUID getParentId() { return parentId; }
    public void setParentId(UUID parentId) { this.parentId = parentId; }

    public String getStateName() { return stateName; }
    public void setStateName(String stateName) { this.stateName = stateName; }

    public String getDistrictName() { return districtName; }
    public void setDistrictName(String districtName) { this.districtName = districtName; }

    public String getContactOfficer() { return contactOfficer; }
    public void setContactOfficer(String contactOfficer) { this.contactOfficer = contactOfficer; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getHeadquartersAddress() { return headquartersAddress; }
    public void setHeadquartersAddress(String headquartersAddress) { this.headquartersAddress = headquartersAddress; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
