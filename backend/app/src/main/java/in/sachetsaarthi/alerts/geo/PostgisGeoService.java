package in.sachetsaarthi.alerts.geo;

import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * PostGIS-backed geographic matching service.
 *
 * <p>Runs native PostGIS queries against the real database. Only active on non-H2 profiles
 * ({@code dev}, {@code postgres}); the H2 {@code test} profile uses {@link NoopGeoService}.</p>
 *
 * <p>Boundary semantics: polygon containment uses <code>ST_Covers</code>, which treats points
 * exactly on the boundary as inside (unlike <code>ST_Contains</code>, which excludes the
 * boundary). Circles use <code>ST_DWithin</code> on <code>geography</code>, giving a
 * metre-accurate geodesic distance so a point exactly on the radius is inside.</p>
 */
@Service
@Profile({"dev", "postgres", "default"})
public class PostgisGeoService implements GeoService {

    /**
     * Finds active alerts whose polygon covers the point OR whose circle is within radius.
     * Excludes non-active statuses and expired/not-yet-effective alerts at the database level.
     */
    private static final String NEARBY_SQL = """
            SELECT a.id AS alert_id, a.event, a.headline, a.severity, a.urgency, a.status,
                   a.effective_time, a.expiry_time, ar.id AS area_id, ar_matcher.match_type
            FROM alerts a
            JOIN alert_areas ar ON ar.alert_id = a.id
            JOIN LATERAL (
                SELECT CASE
                         WHEN ar.polygon IS NOT NULL
                          AND ST_Covers(ar.polygon, ST_SetSRID(ST_MakePoint(?, ?), 4326))
                         THEN 'POLYGON'
                         WHEN ar.circle_center IS NOT NULL AND ar.circle_radius_m IS NOT NULL
                          AND ST_DWithin(
                                ar.circle_center::geography,
                                ST_SetSRID(ST_MakePoint(?, ?), 4326)::geography,
                                ar.circle_radius_m)
                         THEN 'CIRCLE'
                         ELSE NULL
                       END AS match_type
            ) ar_matcher ON ar_matcher.match_type IS NOT NULL
            WHERE a.status = 'ACTIVE'
              AND a.effective_time <= ?
              AND a.expiry_time > ?
            """;

    private final JdbcTemplate jdbcTemplate;

    public PostgisGeoService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GeoMatchResult> findActiveAlertsContaining(GeoPoint point) {
        Instant now = Instant.now();
        Timestamp nowTs = Timestamp.from(now);
        // Parameters: polygon lon, polygon lat, circle lon, circle lat, effective<=now, expiry>now
        List<GeoMatchResult> raw = jdbcTemplate.query(
                NEARBY_SQL,
                new Object[]{
                        point.longitude(), point.latitude(),
                        point.longitude(), point.latitude(),
                        nowTs, nowTs
                },
                new GeoMatchRowMapper());

        // De-duplicate: an alert may have several matching areas; keep the first per alert.
        Map<UUID, GeoMatchResult> byAlert = new LinkedHashMap<>();
        for (GeoMatchResult r : raw) {
            byAlert.putIfAbsent(r.alertId(), r);
        }
        return new ArrayList<>(byAlert.values());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean pointInAlertArea(UUID alertId, GeoPoint point) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1 FROM alert_areas ar
                    WHERE ar.alert_id = ?
                      AND (
                        (ar.polygon IS NOT NULL
                         AND ST_Covers(ar.polygon, ST_SetSRID(ST_MakePoint(?, ?), 4326)))
                        OR
                        (ar.circle_center IS NOT NULL AND ar.circle_radius_m IS NOT NULL
                         AND ST_DWithin(
                               ar.circle_center::geography,
                               ST_SetSRID(ST_MakePoint(?, ?), 4326)::geography,
                               ar.circle_radius_m))
                      )
                )
                """;
        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class,
                alertId, point.longitude(), point.latitude(), point.longitude(), point.latitude());
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean isSpatialEnabled() {
        return true;
    }

    private static final class GeoMatchRowMapper implements RowMapper<GeoMatchResult> {
        @Override
        public GeoMatchResult mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new GeoMatchResult(
                    rs.getObject("alert_id", UUID.class),
                    rs.getString("event"),
                    rs.getString("headline"),
                    Severity.valueOf(rs.getString("severity")),
                    Urgency.valueOf(rs.getString("urgency")),
                    AlertStatus.valueOf(rs.getString("status")),
                    rs.getTimestamp("effective_time").toInstant(),
                    rs.getTimestamp("expiry_time").toInstant(),
                    GeoMatchResult.MatchType.valueOf(rs.getString("match_type")),
                    rs.getObject("area_id", UUID.class)
            );
        }
    }
}
