package in.sachetsaarthi.alerts;

import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import in.sachetsaarthi.alerts.dto.AlertResponse;
import in.sachetsaarthi.alerts.dto.ManualAlertRequest;
import in.sachetsaarthi.alerts.dto.UpdateAlertRequest;
import in.sachetsaarthi.alerts.geo.GeoMatchResult;
import in.sachetsaarthi.alerts.geo.GeoPoint;
import in.sachetsaarthi.alerts.geo.GeoService;
import in.sachetsaarthi.alerts.service.AlertService;
import in.sachetsaarthi.support.PostgresIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies REAL PostGIS spatial operations: geometry persistence, polygon containment
 * (inside/outside/boundary), circle matching (inside/outside/radius edge), and
 * active-alert geographic matching with status/expiry filtering.
 *
 * <p>Runs only against a real PostgreSQL + PostGIS instance (profile {@code postgres}).</p>
 */
@PostgresIntegrationTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PostgisGeoServiceIT {

    @Autowired
    private AlertService alertService;

    @Autowired
    private GeoService geoService;

    @Autowired
    private JdbcTemplate jdbc;

    /**
     * Cleans data created by these tests from the shared PostgreSQL database before each test.
     * These are real-database integration tests, so cleanup must be explicit (an external
     * database is not rolled back automatically).
     */
    @BeforeEach
    void cleanTestData() {
        jdbc.update("DELETE FROM alerts WHERE sender LIKE '%it-sender%' OR sender LIKE '%sender-%'");
    }

    private static final double POLY_LAT_MIN = 25.0;
    private static final double POLY_LON_MIN = 85.0;

    /** Creates an ACTIVE alert with a square polygon covering (25.0..25.5, 85.0..85.5). */
    private UUID createActivePolygonAlert(String identifier) {
        ManualAlertRequest req = new ManualAlertRequest(
                identifier,
                "it-sender@example.gov.in",
                "Flood",
                "Met",
                "Public",
                Urgency.IMMEDIATE,
                Severity.SEVERE,
                Certainty.LIKELY,
                Instant.now().minus(1, ChronoUnit.HOURS),
                Instant.now().minus(1, ChronoUnit.HOURS),
                Instant.now().plus(6, ChronoUnit.HOURS),
                "PostGIS IT flood alert",
                "Flood warning for spatial IT.",
                "Move to higher ground.",
                "en-IN",
                List.of(new ManualAlertRequest.AreaRequest(
                        "Square polygon",
                        List.of(
                                List.of(POLY_LON_MIN, POLY_LAT_MIN),
                                List.of(85.5, POLY_LAT_MIN),
                                List.of(85.5, 25.5),
                                List.of(POLY_LON_MIN, 25.5),
                                List.of(POLY_LON_MIN, POLY_LAT_MIN)),
                        null))
        );
        AlertResponse created = alertService.createManualAlert(req, "it-admin");
        // Activate so it is eligible for geographic matching.
        activate(created.id());
        return created.id();
    }

    private UUID createActiveCircleAlert(String identifier, double lat, double lon, double radiusKm) {
        ManualAlertRequest req = new ManualAlertRequest(
                identifier,
                "it-sender@example.gov.in",
                "Cyclone",
                "Met",
                "Public",
                Urgency.EXPECTED,
                Severity.MODERATE,
                Certainty.POSSIBLE,
                Instant.now().minus(1, ChronoUnit.HOURS),
                null,
                Instant.now().plus(6, ChronoUnit.HOURS),
                "PostGIS IT cyclone alert",
                "Cyclone warning for spatial IT.",
                "Stay indoors.",
                "en-IN",
                List.of(new ManualAlertRequest.AreaRequest(
                        "Circle area",
                        null,
                        new ManualAlertRequest.CircleRequest(lat, lon, radiusKm)))
        );
        AlertResponse created = alertService.createManualAlert(req, "it-admin");
        activate(created.id());
        return created.id();
    }

    private void activate(UUID alertId) {
        jdbc.update("UPDATE alerts SET status = 'ACTIVE' WHERE id = ?", alertId);
    }

    // --- Geometry persistence ---

    @Test
    void geometryColumnsArePersisted() {
        UUID id = createActivePolygonAlert("IT-GEO-PERSIST-1");
        Integer areaCount = jdbc.queryForObject(
                "SELECT count(*) FROM alert_areas ar JOIN alerts a ON a.id = ar.alert_id "
                        + "WHERE a.id = ? AND ar.polygon IS NOT NULL", Integer.class, id);
        assertThat(areaCount).isEqualTo(1);
        Double area = jdbc.queryForObject(
                "SELECT ST_Area(ar.polygon::geography) FROM alert_areas ar JOIN alerts a ON a.id = ar.alert_id "
                        + "WHERE a.id = ?", Double.class, id);
        assertThat(area).isNotNull().isGreaterThan(0.0);
    }

    @Test
    void circleGeometryIsPersisted() {
        UUID id = createActiveCircleAlert("IT-GEO-CIRCLE-PERSIST", 25.25, 85.25, 10);
        Double radius = jdbc.queryForObject(
                "SELECT ar.circle_radius_m FROM alert_areas ar JOIN alerts a ON a.id = ar.alert_id WHERE a.id = ?",
                Double.class, id);
        assertThat(radius).isEqualTo(10000.0);
        String srid = jdbc.queryForObject(
                "SELECT ST_SRID(ar.circle_center)::text FROM alert_areas ar JOIN alerts a ON a.id = ar.alert_id WHERE a.id = ?",
                String.class, id);
        assertThat(srid).isEqualTo("4326");
    }

    // --- Polygon containment ---

    @Test
    void pointInsidePolygonMatches() {
        createActivePolygonAlert("IT-POLY-INSIDE");
        List<GeoMatchResult> matches = geoService.findActiveAlertsContaining(new GeoPoint(25.25, 85.25));
        assertThat(matches).anyMatch(m -> m.matchType() == GeoMatchResult.MatchType.POLYGON);
    }

    @Test
    void pointOutsidePolygonDoesNotMatch() {
        createActivePolygonAlert("IT-POLY-OUTSIDE");
        List<GeoMatchResult> matches = geoService.findActiveAlertsContaining(new GeoPoint(26.0, 86.0));
        assertThat(matches).noneMatch(m -> m.matchType() == GeoMatchResult.MatchType.POLYGON);
    }

    @Test
    void pointOnPolygonBoundaryIsInsideViaStCovers() {
        createActivePolygonAlert("IT-POLY-BOUNDARY");
        // Exactly on the lower-left corner of the square.
        List<GeoMatchResult> matches = geoService.findActiveAlertsContaining(new GeoPoint(POLY_LAT_MIN, POLY_LON_MIN));
        assertThat(matches).anyMatch(m -> m.matchType() == GeoMatchResult.MatchType.POLYGON);
    }

    // --- Circle matching ---

    @Test
    void pointInsideCircleMatches() {
        createActiveCircleAlert("IT-CIRCLE-INSIDE", 25.25, 85.25, 10);
        List<GeoMatchResult> matches = geoService.findActiveAlertsContaining(new GeoPoint(25.3, 85.3));
        assertThat(matches).anyMatch(m -> m.matchType() == GeoMatchResult.MatchType.CIRCLE);
    }

    @Test
    void pointOutsideCircleDoesNotMatch() {
        createActiveCircleAlert("IT-CIRCLE-OUTSIDE", 25.25, 85.25, 10);
        // ~55 km away
        List<GeoMatchResult> matches = geoService.findActiveAlertsContaining(new GeoPoint(25.75, 85.25));
        assertThat(matches).noneMatch(m -> m.matchType() == GeoMatchResult.MatchType.CIRCLE);
    }

    @Test
    void pointNearCircleRadiusBoundary() {
        // 10 km radius at centre (25.25, 85.25). 0.05 deg latitude ~ 5.55 km (inside);
        // 0.12 deg latitude ~ 13.3 km (outside).
        createActiveCircleAlert("IT-CIRCLE-RADIUS", 25.25, 85.25, 10);
        assertThat(geoService.pointInAlertArea(
                findAlertIdByAreaDesc("Circle area"), new GeoPoint(25.30, 85.25))).isTrue();
        assertThat(geoService.pointInAlertArea(
                findAlertIdByAreaDesc("Circle area"), new GeoPoint(25.37, 85.25))).isFalse();
    }

    private UUID findAlertIdByAreaDesc(String areaDesc) {
        return jdbc.queryForObject(
                "SELECT a.id FROM alerts a JOIN alert_areas ar ON ar.alert_id = a.id WHERE ar.area_desc = ? LIMIT 1",
                UUID.class, areaDesc);
    }

    // --- Status and expiry filtering ---

    @Test
    void expiredAlertIsExcludedFromGeographicMatch() {
        UUID id = createActivePolygonAlert("IT-EXPIRED");
        jdbc.update("UPDATE alerts SET status = 'EXPIRED' WHERE id = ?", id);
        List<GeoMatchResult> matches = geoService.findActiveAlertsContaining(new GeoPoint(25.25, 85.25));
        assertThat(matches).noneMatch(m -> m.alertId().equals(id));
    }

    @Test
    void cancelledAlertIsExcludedFromGeographicMatch() {
        UUID id = createActivePolygonAlert("IT-CANCELLED");
        alertService.cancelAlert(id, "IT cancellation", "it-admin");
        List<GeoMatchResult> matches = geoService.findActiveAlertsContaining(new GeoPoint(25.25, 85.25));
        assertThat(matches).noneMatch(m -> m.alertId().equals(id));
    }

    @Test
    void futureEffectiveAlertIsExcluded() {
        ManualAlertRequest req = new ManualAlertRequest(
                "IT-FUTURE", "it-sender@example.gov.in", "Flood", "Met", "Public",
                Urgency.FUTURE, Severity.MINOR, Certainty.POSSIBLE,
                Instant.now().plus(2, ChronoUnit.HOURS),
                null,
                Instant.now().plus(8, ChronoUnit.HOURS),
                "Future alert", "Not yet effective.", null, "en-IN",
                List.of(new ManualAlertRequest.AreaRequest("Future square",
                        List.of(List.of(85.0, 25.0), List.of(85.5, 25.0), List.of(85.5, 25.5), List.of(85.0, 25.5)),
                        null)));
        AlertResponse created = alertService.createManualAlert(req, "it-admin");
        activate(created.id());
        List<GeoMatchResult> matches = geoService.findActiveAlertsContaining(new GeoPoint(25.25, 85.25));
        assertThat(matches).noneMatch(m -> m.alertId().equals(created.id()));
    }

    @Test
    void multipleOverlappingAlertsAllMatch() {
        createActivePolygonAlert("IT-OVERLAP-POLY");
        createActiveCircleAlert("IT-OVERLAP-CIRCLE", 25.25, 85.25, 10);
        List<GeoMatchResult> matches = geoService.findActiveAlertsContaining(new GeoPoint(25.25, 85.25));
        assertThat(matches).hasSizeGreaterThanOrEqualTo(2);
    }

    // --- Alert lifecycle persistence ---

    @Test
    void updatePersistsAndSurvivesReRead() {
        UUID id = createActivePolygonAlert("IT-UPDATE");
        alertService.updateAlert(id, new UpdateAlertRequest(
                "Updated headline", "Updated description", "Updated instruction",
                Severity.EXTREME, Urgency.IMMEDIATE, Certainty.OBSERVED,
                Instant.now().minus(1, ChronoUnit.HOURS), null,
                Instant.now().plus(12, ChronoUnit.HOURS)), "it-admin");
        AlertResponse reread = alertService.getById(id);
        assertThat(reread.headline()).isEqualTo("Updated headline");
        assertThat(reread.severity()).isEqualTo(Severity.EXTREME);
    }
}
