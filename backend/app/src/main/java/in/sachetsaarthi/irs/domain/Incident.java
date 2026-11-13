package in.sachetsaarthi.irs.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    private UUID id;

    @Column(name = "incident_number", nullable = false, unique = true, length = 64)
    private String incidentNumber;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "disaster_type", nullable = false, length = 64)
    private DisasterType disasterType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private IncidentSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private IncidentStatus status;

    @Column(name = "administrative_unit_id", nullable = false)
    private UUID administrativeUnitId;

    @Column(name = "incident_commander_name")
    private String incidentCommanderName;

    @Column(name = "irt_activated", nullable = false)
    private boolean irtActivated;

    @Column(name = "irt_activation_time")
    private Instant irtActivationTime;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column(name = "radius_km")
    private Double radiusKm;

    @Column(name = "is_demonstration", nullable = false)
    private boolean isDemonstration;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Incident() {
        this.id = UUID.randomUUID();
        this.status = IncidentStatus.ACTIVE;
        this.irtActivated = false;
        this.isDemonstration = false;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public Incident(UUID id, String incidentNumber, String title, DisasterType disasterType,
                    IncidentSeverity severity, IncidentStatus status, UUID administrativeUnitId,
                    String incidentCommanderName, boolean irtActivated, Instant irtActivationTime,
                    String description, Double latitude, Double longitude, Double radiusKm,
                    boolean isDemonstration) {
        this.id = id != null ? id : UUID.randomUUID();
        this.incidentNumber = incidentNumber;
        this.title = title;
        this.disasterType = disasterType;
        this.severity = severity;
        this.status = status != null ? status : IncidentStatus.ACTIVE;
        this.administrativeUnitId = administrativeUnitId;
        this.incidentCommanderName = incidentCommanderName;
        this.irtActivated = irtActivated;
        this.irtActivationTime = irtActivationTime;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.radiusKm = radiusKm;
        this.isDemonstration = isDemonstration;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getIncidentNumber() { return incidentNumber; }
    public void setIncidentNumber(String incidentNumber) { this.incidentNumber = incidentNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public DisasterType getDisasterType() { return disasterType; }
    public void setDisasterType(DisasterType disasterType) { this.disasterType = disasterType; }

    public IncidentSeverity getSeverity() { return severity; }
    public void setSeverity(IncidentSeverity severity) { this.severity = severity; }

    public IncidentStatus getStatus() { return status; }
    public void setStatus(IncidentStatus status) { this.status = status; }

    public UUID getAdministrativeUnitId() { return administrativeUnitId; }
    public void setAdministrativeUnitId(UUID administrativeUnitId) { this.administrativeUnitId = administrativeUnitId; }

    public String getIncidentCommanderName() { return incidentCommanderName; }
    public void setIncidentCommanderName(String incidentCommanderName) { this.incidentCommanderName = incidentCommanderName; }

    public boolean isIrtActivated() { return irtActivated; }
    public void setIrtActivated(boolean irtActivated) { this.irtActivated = irtActivated; }

    public Instant getIrtActivationTime() { return irtActivationTime; }
    public void setIrtActivationTime(Instant irtActivationTime) { this.irtActivationTime = irtActivationTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Double getRadiusKm() { return radiusKm; }
    public void setRadiusKm(Double radiusKm) { this.radiusKm = radiusKm; }

    public boolean isDemonstration() { return isDemonstration; }
    public void setDemonstration(boolean demonstration) { isDemonstration = demonstration; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
