package in.sachetsaarthi.alerts;

import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import in.sachetsaarthi.alerts.dto.AlertResponse;
import in.sachetsaarthi.alerts.dto.ManualAlertRequest;
import in.sachetsaarthi.alerts.service.AlertService;
import in.sachetsaarthi.support.PostgresIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies PostgreSQL persistence, retrieval, pagination, unique constraints, and transaction
 * behaviour against a real PostgreSQL database. Data written here remains in the database and
 * is verified again by the restart persistence check in the Milestone 2 verification pass.
 *
 * <p>Runs only against a real PostgreSQL instance (profile {@code postgres}).</p>
 */
@PostgresIntegrationTest
class PostgresPersistenceIT {

    @Autowired
    private AlertService alertService;

    @Autowired
    private JdbcTemplate jdbc;

    private ManualAlertRequest req(String identifier) {
        return new ManualAlertRequest(
                identifier, "it-persist@example.gov.in", "Flood", "Met", "Public",
                Urgency.IMMEDIATE, Severity.SEVERE, Certainty.LIKELY,
                Instant.now().minus(1, ChronoUnit.HOURS), null,
                Instant.now().plus(6, ChronoUnit.HOURS),
                "Persistence IT alert", "Persistence test.", "Act safely.", "en-IN",
                List.of());
    }

    @Test
    void insertRetrieveAndPaginationWork() {
        jdbc.update("DELETE FROM alerts WHERE sender = 'it-persist@example.gov.in'");
        for (int i = 0; i < 5; i++) {
            alertService.createManualAlert(req("IT-PERSIST-" + i), "it-admin");
        }
        var page = alertService.list(null, PageRequest.of(0, 3));
        assertThat(page.getContent()).isNotEmpty();
        assertThat(page.getSize()).isEqualTo(3);
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(5);

        UUID firstId = alertService.list(null, PageRequest.of(0, 1)).getContent().get(0).id();
        AlertResponse fetched = alertService.getById(firstId);
        assertThat(fetched.id()).isEqualTo(firstId);
    }

    @Test
    void uniqueConstraintPreventsDuplicateSenderIdentifier() {
        jdbc.update("DELETE FROM alerts WHERE sender = 'it-persist@example.gov.in'");
        alertService.createManualAlert(req("IT-UNIQ-1"), "it-admin");
        try {
            alertService.createManualAlert(req("IT-UNIQ-1"), "it-admin");
        } catch (Exception e) {
            // Application-level duplicate check expected.
            assertThat(e.getMessage()).containsIgnoringCase("duplicate");
        }
        Integer count = jdbc.queryForObject(
                "SELECT count(*) FROM alerts WHERE identifier = 'IT-UNIQ-1'", Integer.class);
        assertThat(count).isEqualTo(1);
    }

    @Test
    void transactionRollbackLeavesNoPartialData() {
        jdbc.update("DELETE FROM alerts WHERE sender = 'it-persist@example.gov.in'");
        int before = jdbc.queryForObject("SELECT count(*) FROM alerts", Integer.class);
        // Attempt an invalid alert (expiry before effective) — must not persist.
        ManualAlertRequest invalid = new ManualAlertRequest(
                "IT-ROLLBACK-1", "it-persist@example.gov.in", "Flood", "Met", "Public",
                Urgency.IMMEDIATE, Severity.SEVERE, Certainty.LIKELY,
                Instant.now(), null, Instant.now().minus(1, ChronoUnit.HOURS),
                "Invalid", "Invalid", null, "en-IN", List.of());
        try {
            alertService.createManualAlert(invalid, "it-admin");
        } catch (Exception expected) {
            // expected
        }
        int after = jdbc.queryForObject("SELECT count(*) FROM alerts", Integer.class);
        assertThat(after).isEqualTo(before);
    }
}
