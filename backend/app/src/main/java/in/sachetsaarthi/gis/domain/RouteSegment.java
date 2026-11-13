package in.sachetsaarthi.gis.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "route_segments")
public class RouteSegment {

    @Id
    private UUID id;

    @Column(name = "incident_id")
    private UUID incidentId;

    @Column(name = "route_name", nullable = false)
    private String routeName;

    @Column(name = "start_point_name", nullable = false)
    private String startPointName;

    @Column(name = "end_point_name", nullable = false)
    private String endPointName;

    @Column(name = "start_lat", nullable = false)
    private Double startLat;

    @Column(name = "start_lon", nullable = false)
    private Double startLon;

    @Column(name = "end_lat", nullable = false)
    private Double endLat;

    @Column(name = "end_lon", nullable = false)
    private Double endLon;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RouteStatus status;

    @Column(name = "road_condition", length = 128)
    private String roadCondition;

    @Column(name = "hazard_type", length = 64)
    private String hazardType;

    @Column(name = "water_depth_cm")
    private Integer waterDepthCm;

    @Column(name = "safe_for_four_wheelers", nullable = false)
    private boolean safeForFourWheelers;

    @Column(name = "safe_for_heavy_vehicles", nullable = false)
    private boolean safeForHeavyVehicles;

    @Column(name = "safe_for_pedestrians", nullable = false)
    private boolean safeForPedestrians;

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "verified_by")
    private String verifiedBy;

    @Column(name = "verification_source")
    private String verificationSource;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_demonstration", nullable = false)
    private boolean isDemonstration;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public RouteSegment() {
        this.id = UUID.randomUUID();
        this.status = RouteStatus.OPEN;
        this.waterDepthCm = 0;
        this.safeForFourWheelers = true;
        this.safeForHeavyVehicles = true;
        this.safeForPedestrians = true;
        this.isDemonstration = false;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public RouteSegment(UUID id, UUID incidentId, String routeName, String startPointName,
                        String endPointName, Double startLat, Double startLon, Double endLat,
                        Double endLon, RouteStatus status, String roadCondition, String hazardType,
                        Integer waterDepthCm, boolean safeForFourWheelers, boolean safeForHeavyVehicles,
                        boolean safeForPedestrians, String verifiedBy, String notes, boolean isDemonstration) {
        this.id = id != null ? id : UUID.randomUUID();
        this.incidentId = incidentId;
        this.routeName = routeName;
        this.startPointName = startPointName;
        this.endPointName = endPointName;
        this.startLat = startLat;
        this.startLon = startLon;
        this.endLat = endLat;
        this.endLon = endLon;
        this.status = status != null ? status : RouteStatus.OPEN;
        this.roadCondition = roadCondition;
        this.hazardType = hazardType;
        this.waterDepthCm = waterDepthCm != null ? waterDepthCm : 0;
        this.safeForFourWheelers = safeForFourWheelers;
        this.safeForHeavyVehicles = safeForHeavyVehicles;
        this.safeForPedestrians = safeForPedestrians;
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

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getStartPointName() { return startPointName; }
    public void setStartPointName(String startPointName) { this.startPointName = startPointName; }

    public String getEndPointName() { return endPointName; }
    public void setEndPointName(String endPointName) { this.endPointName = endPointName; }

    public Double getStartLat() { return startLat; }
    public void setStartLat(Double startLat) { this.startLat = startLat; }

    public Double getStartLon() { return startLon; }
    public void setStartLon(Double startLon) { this.startLon = startLon; }

    public Double getEndLat() { return endLat; }
    public void setEndLat(Double endLat) { this.endLat = endLat; }

    public Double getEndLon() { return endLon; }
    public void setEndLon(Double endLon) { this.endLon = endLon; }

    public RouteStatus getStatus() { return status; }
    public void setStatus(RouteStatus status) { this.status = status; }

    public String getRoadCondition() { return roadCondition; }
    public void setRoadCondition(String roadCondition) { this.roadCondition = roadCondition; }

    public String getHazardType() { return hazardType; }
    public void setHazardType(String hazardType) { this.hazardType = hazardType; }

    public Integer getWaterDepthCm() { return waterDepthCm; }
    public void setWaterDepthCm(Integer waterDepthCm) { this.waterDepthCm = waterDepthCm; }

    public boolean isSafeForFourWheelers() { return safeForFourWheelers; }
    public void setSafeForFourWheelers(boolean safeForFourWheelers) { this.safeForFourWheelers = safeForFourWheelers; }

    public boolean isSafeForHeavyVehicles() { return safeForHeavyVehicles; }
    public void setSafeForHeavyVehicles(boolean safeForHeavyVehicles) { this.safeForHeavyVehicles = safeForHeavyVehicles; }

    public boolean isSafeForPedestrians() { return safeForPedestrians; }
    public void setSafeForPedestrians(boolean safeForPedestrians) { this.safeForPedestrians = safeForPedestrians; }

    public Instant getLastVerifiedAt() { return lastVerifiedAt; }
    public void setLastVerifiedAt(Instant lastVerifiedAt) { this.lastVerifiedAt = lastVerifiedAt; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public String getVerificationSource() { return verificationSource; }
    public void setVerificationSource(String verificationSource) { this.verificationSource = verificationSource; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isDemonstration() { return isDemonstration; }
    public void setDemonstration(boolean demonstration) { isDemonstration = demonstration; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
