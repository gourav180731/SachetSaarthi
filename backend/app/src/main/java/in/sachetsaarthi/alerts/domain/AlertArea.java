package in.sachetsaarthi.alerts.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Geographic area of an alert. Stores a human-readable description plus an optional
 * polygon ({@code areaDesc} / {@code polygon}) or circle ({@code circle}) as GeoJSON text.
 *
 * <p>Geometry is stored as GeoJSON text for portability across PostgreSQL/PostGIS and the
 * H2 test database. PostGIS spatial columns and indexes are added in Phase 7
 * (docs/location/GIS_AND_LOCATION.md). This keeps Milestone 1 verifiable without requiring
 * PostGIS in the test environment.</p>
 */
@Entity
@Table(name = "alert_areas")
public class AlertArea {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "alert_id", nullable = false)
    private Alert alert;

    @Column(name = "area_desc", length = 1024)
    private String areaDescription;

    /** GeoJSON polygon, e.g. {"type":"Polygon","coordinates":[[[lon,lat],...]]}. */
    @Column(name = "polygon_geojson", columnDefinition = "text")
    private String polygonGeoJson;

    /** GeoJSON circle as a point + radius, e.g. {"lat":..,"lon":..,"radiusKm":..}. */
    @Column(name = "circle_geojson", columnDefinition = "text")
    private String circleGeoJson;

    protected AlertArea() {
        // JPA
    }

    public AlertArea(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    public Alert getAlert() {
        return alert;
    }

    void setAlert(Alert alert) {
        this.alert = alert;
    }

    public String getAreaDescription() {
        return areaDescription;
    }

    public void setAreaDescription(String areaDescription) {
        this.areaDescription = areaDescription;
    }

    public String getPolygonGeoJson() {
        return polygonGeoJson;
    }

    public void setPolygonGeoJson(String polygonGeoJson) {
        this.polygonGeoJson = polygonGeoJson;
    }

    public String getCircleGeoJson() {
        return circleGeoJson;
    }

    public void setCircleGeoJson(String circleGeoJson) {
        this.circleGeoJson = circleGeoJson;
    }
}
