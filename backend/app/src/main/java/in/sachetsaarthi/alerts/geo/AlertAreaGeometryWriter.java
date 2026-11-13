package in.sachetsaarthi.alerts.geo;

import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Writes PostGIS geometry columns for alert areas using native SQL.
 *
 * <p>Geometry columns are intentionally not mapped in the JPA entity so the H2 profile keeps
 * working. On spatial profiles ({@code dev}, {@code postgres}) this component populates the
 * {@code polygon}, {@code circle_center} and {@code circle_radius_m} columns from the
 * GeoJSON/structured inputs.</p>
 */
@Component
@Profile({"dev", "postgres", "default"})
public class AlertAreaGeometryWriter {

    private final JdbcTemplate jdbcTemplate;

    public AlertAreaGeometryWriter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Sets a polygon geometry from a GeoJSON Polygon string. Malformed GeoJSON is ignored
     * (the GeoJSON text column still preserves the original data).
     */
    public void setPolygonFromGeoJson(UUID areaId, String polygonGeoJson) {
        if (polygonGeoJson == null || polygonGeoJson.isBlank()) {
            return;
        }
        jdbcTemplate.update("""
                UPDATE alert_areas
                SET polygon = ST_SetSRID(ST_GeomFromGeoJSON(?), 4326)
                WHERE id = ?
                """, polygonGeoJson, areaId);
    }

    /** Sets a circle centre point and radius (metres) for an alert area. */
    public void setCircle(UUID areaId, double latitude, double longitude, double radiusMetres) {
        jdbcTemplate.update("""
                UPDATE alert_areas
                SET circle_center = ST_SetSRID(ST_MakePoint(?, ?), 4326),
                    circle_radius_m = ?
                WHERE id = ?
                """, longitude, latitude, radiusMetres, areaId);
    }
}
