package in.sachetsaarthi.gis.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "hazard_zones")
public class HazardZone {

    @Id
    private UUID id;

    @Column(name = "incident_id", nullable = false)
    private UUID incidentId;

    @Column(name = "zone_name", nullable = false)
    private String zoneName;

    @Column(name = "hazard_type", nullable = false, length = 64)
    private String hazardType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private HazardSeverity severity;

    @Column(name = "center_lat", nullable = false)
    private Double centerLat;

    @Column(name = "center_lon", nullable = false)
    private Double centerLon;

    @Column(name = "radius_meters", nullable = false)
    private Double radiusMeters;

    @Column(name = "water_depth_cm")
    private Integer waterDepthCm;

    @Column(name = "evacuation_ordered", nullable = false)
    private boolean evacuationOrdered;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "reported_at", nullable = false)
    private Instant reportedAt;

    @Column(name = "verified_by")
    private String verifiedBy;

    @Column(name = "is_demonstration", nullable = false)
    private boolean isDemonstration;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public HazardZone() {
        this.id = UUID.randomUUID();
        this.severity = HazardSeverity.MODERATE;
        this.evacuationOrdered = false;
        this.active = true;
        this.reportedAt = Instant.now();
        this.createdAt = Instant.now();
    }

    public HazardZone(UUID id, UUID incidentId, String zoneName, String hazardType,
                      HazardSeverity severity, Double centerLat, Double centerLon,
                      Double radiusMeters, Integer waterDepthCm, boolean evacuationOrdered,
                      boolean active, String verifiedBy, boolean isDemonstration) {
        this.id = id != null ? id : UUID.randomUUID();
        this.incidentId = incidentId;
        this.zoneName = zoneName;
        this.hazardType = hazardType;
        this.severity = severity;
        this.centerLat = centerLat;
        this.centerLon = centerLon;
        this.radiusMeters = radiusMeters;
        this.waterDepthCm = waterDepthCm;
        this.evacuationOrdered = evacuationOrdered;
        this.active = active;
        this.reportedAt = Instant.now();
        this.verifiedBy = verifiedBy;
        this.isDemonstration = isDemonstration;
        this.createdAt = Instant.now();
    }

    public boolean containsPoint(double lat, double lon) {
        final int R = 6371000; // in metres
        double latDistance = Math.toRadians(centerLat - lat);
        double lonDistance = Math.toRadians(centerLon - lon);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(centerLat))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distanceMeters = R * c;
        return distanceMeters <= radiusMeters;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getIncidentId() { return incidentId; }
    public void setIncidentId(UUID incidentId) { this.incidentId = incidentId; }

    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }

    public String getHazardType() { return hazardType; }
    public void setHazardType(String hazardType) { this.hazardType = hazardType; }

    public HazardSeverity getSeverity() { return severity; }
    public void setSeverity(HazardSeverity severity) { this.severity = severity; }

    public Double getCenterLat() { return centerLat; }
    public void setCenterLat(Double centerLat) { this.centerLat = centerLat; }

    public Double getCenterLon() { return centerLon; }
    public void setCenterLon(Double centerLon) { this.centerLon = centerLon; }

    public Double getRadiusMeters() { return radiusMeters; }
    public void setRadiusMeters(Double radiusMeters) { this.radiusMeters = radiusMeters; }

    public Integer getWaterDepthCm() { return waterDepthCm; }
    public void setWaterDepthCm(Integer waterDepthCm) { this.waterDepthCm = waterDepthCm; }

    public boolean isEvacuationOrdered() { return evacuationOrdered; }
    public void setEvacuationOrdered(boolean evacuationOrdered) { this.evacuationOrdered = evacuationOrdered; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Instant getReportedAt() { return reportedAt; }
    public void setReportedAt(Instant reportedAt) { this.reportedAt = reportedAt; }

    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }

    public boolean isDemonstration() { return isDemonstration; }
    public void setDemonstration(boolean demonstration) { isDemonstration = demonstration; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
