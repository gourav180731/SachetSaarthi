package in.sachetsaarthi.irs.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "irs_personnel")
public class IrsPersonnel {

    @Id
    private UUID id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false, length = 128)
    private String designation;

    @Column(name = "agency_or_department", nullable = false, length = 128)
    private String agencyOrDepartment;

    @Column(name = "phone_number", nullable = false, length = 32)
    private String phoneNumber;

    @Column(length = 128)
    private String email;

    @Column(name = "badge_number", length = 64)
    private String badgeNumber;

    @Column(name = "station_location")
    private String stationLocation;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public IrsPersonnel() {
        this.id = UUID.randomUUID();
        this.active = true;
        this.createdAt = Instant.now();
    }

    public IrsPersonnel(UUID id, String fullName, String designation, String agencyOrDepartment,
                        String phoneNumber, String email, String badgeNumber, String stationLocation, boolean active) {
        this.id = id != null ? id : UUID.randomUUID();
        this.fullName = fullName;
        this.designation = designation;
        this.agencyOrDepartment = agencyOrDepartment;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.badgeNumber = badgeNumber;
        this.stationLocation = stationLocation;
        this.active = active;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public String getAgencyOrDepartment() { return agencyOrDepartment; }
    public void setAgencyOrDepartment(String agencyOrDepartment) { this.agencyOrDepartment = agencyOrDepartment; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBadgeNumber() { return badgeNumber; }
    public void setBadgeNumber(String badgeNumber) { this.badgeNumber = badgeNumber; }

    public String getStationLocation() { return stationLocation; }
    public void setStationLocation(String stationLocation) { this.stationLocation = stationLocation; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
