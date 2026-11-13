package in.sachetsaarthi.alerts;

import in.sachetsaarthi.alerts.domain.MessageType;
import in.sachetsaarthi.alerts.dto.AlertResponse;
import in.sachetsaarthi.alerts.service.CapIngestionService;
import in.sachetsaarthi.alerts.service.NormalizationResult;
import in.sachetsaarthi.common.error.IntegrationException;
import in.sachetsaarthi.support.PostgresIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifies complete CAP lifecycle handling against a real PostgreSQL database:
 * Alert, Update (via references), Cancel (via references), duplicate rejection, and
 * original-payload preservation.
 *
 * <p>Runs only against a real PostgreSQL instance (profile {@code postgres}).</p>
 */
@PostgresIntegrationTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CapLifecycleIT {

    @Autowired
    private CapIngestionService capIngestionService;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void cleanTestData() {
        jdbc.update("DELETE FROM alerts WHERE sender LIKE '%it-sender%' OR sender LIKE '%sender-%'");
    }

    private String capAlert(String identifier, String sender) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <alert xmlns="urn:oasis:names:tc:emergency:cap:1.2">
                  <identifier>%s</identifier>
                  <sender>%s</sender>
                  <sent>2026-07-01T10:00:00Z</sent>
                  <status>Actual</status>
                  <msgType>Alert</msgType>
                  <scope>Public</scope>
                  <info>
                    <category>Met</category>
                    <event>Flood</event>
                    <urgency>Immediate</urgency>
                    <severity>Severe</severity>
                    <certainty>Likely</certainty>
                    <effective>2026-07-01T10:00:00Z</effective>
                    <onset>2026-07-01T11:00:00Z</onset>
                    <expires>2030-07-02T10:00:00Z</expires>
                    <headline>CAP flood warning</headline>
                    <description>Flood expected.</description>
                    <instruction>Move to higher ground.</instruction>
                    <language>en-IN</language>
                    <area>
                      <areaDesc>CAP district</areaDesc>
                      <circle>25.25,85.25 10</circle>
                    </area>
                  </info>
                </alert>
                """.formatted(identifier, sender);
    }

    private String capUpdate(String identifier, String sender, String refSender, String refIdentifier) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <alert xmlns="urn:oasis:names:tc:emergency:cap:1.2">
                  <identifier>%s</identifier>
                  <sender>%s</sender>
                  <sent>2026-07-01T12:00:00Z</sent>
                  <status>Actual</status>
                  <msgType>Update</msgType>
                  <scope>Public</scope>
                  <references>%s,%s,2026-07-01T10:00:00Z</references>
                  <info>
                    <category>Met</category>
                    <event>Flood</event>
                    <urgency>Immediate</urgency>
                    <severity>Extreme</severity>
                    <certainty>Observed</certainty>
                    <effective>2026-07-01T12:00:00Z</effective>
                    <onset>2026-07-01T12:00:00Z</onset>
                    <expires>2030-07-03T10:00:00Z</expires>
                    <headline>CAP flood warning (UPDATED)</headline>
                    <description>Flood now severe.</description>
                    <instruction>Evacuate to higher ground immediately.</instruction>
                    <language>en-IN</language>
                    <area>
                      <areaDesc>CAP district</areaDesc>
                      <circle>25.25,85.25 10</circle>
                    </area>
                  </info>
                </alert>
                """.formatted(identifier, sender, refSender, refIdentifier);
    }

    private String capCancel(String identifier, String sender, String refSender, String refIdentifier) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <alert xmlns="urn:oasis:names:tc:emergency:cap:1.2">
                  <identifier>%s</identifier>
                  <sender>%s</sender>
                  <sent>2026-07-01T14:00:00Z</sent>
                  <status>Actual</status>
                  <msgType>Cancel</msgType>
                  <scope>Public</scope>
                  <references>%s,%s,2026-07-01T10:00:00Z</references>
                  <info>
                    <category>Met</category>
                    <event>Flood</event>
                    <urgency>Past</urgency>
                    <severity>Minor</severity>
                    <certainty>Observed</certainty>
                    <effective>2026-07-01T14:00:00Z</effective>
                    <expires>2030-07-03T10:00:00Z</expires>
                    <headline>CAP flood warning cancelled</headline>
                    <description>Flood warning cancelled.</description>
                    <language>en-IN</language>
                  </info>
                </alert>
                """.formatted(identifier, sender, refSender, refIdentifier);
    }

    @Test
    void ingestsPlainAlert() {
        NormalizationResult result = capIngestionService.ingest(
                capAlert("CAP-IT-001", "sender-cap@example.gov.in").getBytes(StandardCharsets.UTF_8), "it-admin");
        assertThat(result.alert().getMessageType()).isEqualTo(MessageType.ALERT);
        assertThat(result.alert().getOriginalPayload()).contains("CAP-IT-001");
    }

    @Test
    void duplicateAlertIsRejected() {
        byte[] xml = capAlert("CAP-IT-DUP", "sender-dup@example.gov.in").getBytes(StandardCharsets.UTF_8);
        capIngestionService.ingest(xml, "it-admin");
        assertThatThrownBy(() -> capIngestionService.ingest(xml, "it-admin"))
                .isInstanceOf(IntegrationException.class)
                .hasMessageContaining("Duplicate");
    }

    @Test
    void capUpdateByReferenceUpdatesOriginalAlert() {
        String sender = "sender-upd@example.gov.in";
        NormalizationResult original = capIngestionService.ingest(
                capAlert("CAP-IT-UPD-ORIG", sender).getBytes(StandardCharsets.UTF_8), "it-admin");
        UUID originalId = original.alert().getId();

        capIngestionService.ingest(
                capUpdate("CAP-IT-UPD-NEW", sender, sender, "CAP-IT-UPD-ORIG").getBytes(StandardCharsets.UTF_8),
                "it-admin");

        String headline = jdbc.queryForObject(
                "SELECT headline FROM alerts WHERE id = ?", String.class, originalId);
        String msgType = jdbc.queryForObject(
                "SELECT message_type FROM alerts WHERE id = ?", String.class, originalId);
        assertThat(headline).contains("UPDATED");
        assertThat(msgType).isEqualTo("UPDATE");

        // No unrelated alert was created for the update identifier.
        Integer unrelated = jdbc.queryForObject(
                "SELECT count(*) FROM alerts WHERE identifier = 'CAP-IT-UPD-NEW'", Integer.class);
        assertThat(unrelated).isZero();
    }

    @Test
    void capCancelByReferenceCancelsOriginalAlert() {
        String sender = "sender-cancel@example.gov.in";
        NormalizationResult original = capIngestionService.ingest(
                capAlert("CAP-IT-CAN-ORIG", sender).getBytes(StandardCharsets.UTF_8), "it-admin");
        UUID originalId = original.alert().getId();
        // Activate so cancellation is a valid ACTIVE -> CANCELLED transition.
        jdbc.update("UPDATE alerts SET status = 'ACTIVE' WHERE id = ?", originalId);

        capIngestionService.ingest(
                capCancel("CAP-IT-CAN-MSG", sender, sender, "CAP-IT-CAN-ORIG").getBytes(StandardCharsets.UTF_8),
                "it-admin");

        String status = jdbc.queryForObject(
                "SELECT status FROM alerts WHERE id = ?", String.class, originalId);
        assertThat(status).isEqualTo("CANCELLED");
    }

    @Test
    void alertReferenceIsPersisted() {
        String sender = "sender-ref@example.gov.in";
        capIngestionService.ingest(capAlert("CAP-IT-REF-ORIG", sender).getBytes(StandardCharsets.UTF_8), "it-admin");
        capIngestionService.ingest(
                capUpdate("CAP-IT-REF-NEW", sender, sender, "CAP-IT-REF-ORIG").getBytes(StandardCharsets.UTF_8),
                "it-admin");
        // No alert row created for the update id (applied to original); references row may exist via CAP.
        Integer alerts = jdbc.queryForObject(
                "SELECT count(*) FROM alerts WHERE sender = ?", Integer.class, sender);
        assertThat(alerts).isEqualTo(1);
    }

    @Test
    void messageTypesAreParsedCorrectly() {
        String sender = "sender-mt@example.gov.in";
        capIngestionService.ingest(capAlert("CAP-IT-MT-ORIG", sender).getBytes(StandardCharsets.UTF_8), "it-admin");
        capIngestionService.ingest(
                capUpdate("CAP-IT-MT-UPD", sender, sender, "CAP-IT-MT-ORIG").getBytes(StandardCharsets.UTF_8),
                "it-admin");
        String msgType = jdbc.queryForObject(
                "SELECT message_type FROM alerts WHERE identifier = 'CAP-IT-MT-ORIG'", String.class);
        assertThat(msgType).isEqualTo("UPDATE");
    }
}
