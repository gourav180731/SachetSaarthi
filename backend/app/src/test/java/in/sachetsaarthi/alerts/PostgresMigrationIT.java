package in.sachetsaarthi.alerts;

import in.sachetsaarthi.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that Flyway migrations apply to a real PostgreSQL database and that the expected
 * schema objects (tables, constraints, indexes, PostGIS extension) actually exist.
 *
 * <p>Runs only against a real PostgreSQL instance (profile {@code postgres}). This is NOT an
 * H2 test and must not be treated as H2 verification.</p>
 */
@PostgresIntegrationTest
class PostgresMigrationIT {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void flywayAppliedBothMigrations() {
        Integer applied = jdbc.queryForObject(
                "SELECT count(*) FROM flyway_schema_history WHERE success = true AND version IN ('1','2')",
                Integer.class);
        assertThat(applied).isEqualTo(2);
    }

    @Test
    void coreTablesExist() {
        List<String> tables = jdbc.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'",
                String.class);
        assertThat(tables).contains(
                "alerts", "alert_areas", "alert_sources", "alert_history",
                "alert_references", "alert_instructions", "audit_events");
    }

    @Test
    void postgisExtensionIsInstalled() {
        String version = jdbc.queryForObject("SELECT PostGIS_Full_Version()", String.class);
        assertThat(version).contains("POSTGIS");
        String extVersion = jdbc.queryForObject(
                "SELECT extversion FROM pg_extension WHERE extname = 'postgis'", String.class);
        assertThat(extVersion).isNotBlank();
    }

    @Test
    void spatialColumnsExistOnAlertAreas() {
        List<String> columns = jdbc.queryForList(
                "SELECT column_name FROM information_schema.columns WHERE table_name = 'alert_areas'",
                String.class);
        assertThat(columns).contains("polygon", "circle_center", "circle_radius_m", "polygon_geojson", "circle_geojson");
    }

    @Test
    void spatialGiSTIndexesExist() {
        List<Map<String, Object>> indexes = jdbc.queryForList(
                "SELECT indexname, indexdef FROM pg_indexes WHERE tablename = 'alert_areas'");
        List<String> defs = indexes.stream().map(m -> (String) m.get("indexdef")).toList();
        assertThat(defs).anyMatch(d -> d.contains("USING gist") && d.contains("polygon"));
        assertThat(defs).anyMatch(d -> d.contains("USING gist") && d.contains("circle_center"));
    }

    @Test
    void uniqueConstraintOnSenderIdentifierExists() {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM pg_constraint WHERE conname = 'uq_alerts_sender_identifier'",
                Integer.class);
        assertThat(count).isEqualTo(1);
    }

    @Test
    void foreignKeyOnAlertAreasExists() {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM pg_constraint WHERE conname = 'fk_alert_areas_alert'",
                Integer.class);
        assertThat(count).isEqualTo(1);
    }

    @Test
    void spatialSridChecksExist() {
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM pg_constraint WHERE conname IN "
                        + "('chk_alert_areas_polygon_srid','chk_alert_areas_circle_center_srid')",
                Integer.class);
        assertThat(count).isEqualTo(2);
    }
}
