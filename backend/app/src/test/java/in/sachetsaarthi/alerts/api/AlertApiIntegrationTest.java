package in.sachetsaarthi.alerts.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import in.sachetsaarthi.alerts.dto.ManualAlertRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end API tests for alert ingestion and lifecycle (Milestone 1).
 * Runs against H2 with the {@code test} profile.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AlertApiIntegrationTest {

    private static final String ADMIN_KEY = "test-admin-key";

    @Autowired
    private MockMvc mockMvc;

    // Jackson 2 ObjectMapper constructed directly: Spring Boot 4 defaults to Jackson 3,
    // so a Jackson 2 ObjectMapper bean is not auto-configured.
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private ManualAlertRequest validManualAlert(String identifier, Instant expiry) {
        return new ManualAlertRequest(
                identifier,
                "test-admin@example.gov.in",
                "Flood",
                "Met",
                "Public",
                Urgency.IMMEDIATE,
                Severity.SEVERE,
                Certainty.LIKELY,
                Instant.now(),
                Instant.now().plus(1, ChronoUnit.HOURS),
                expiry,
                "Flood warning for district X",
                "Heavy rainfall expected to cause flooding.",
                "Move to higher ground. Avoid riverbanks.",
                "en-IN",
                List.of(new ManualAlertRequest.AreaRequest(
                        "District X riverbank",
                        List.of(List.of(85.0, 25.0), List.of(85.5, 25.0), List.of(85.5, 25.5)),
                        new ManualAlertRequest.CircleRequest(25.25, 85.25, 10.0)))
        );
    }

    @Test
    void healthEndpointIsPublicAndUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void createManualAlertRequiresAdminKey() throws Exception {
        String body = objectMapper.writeValueAsString(validManualAlert("NO-AUTH-1", Instant.now().plus(1, ChronoUnit.HOURS)));
        mockMvc.perform(post("/api/v1/alerts/manual")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void createAndRetrieveManualAlert() throws Exception {
        String body = objectMapper.writeValueAsString(validManualAlert("FLOOD-001", Instant.now().plus(6, ChronoUnit.HOURS)));

        String responseJson = mockMvc.perform(post("/api/v1/alerts/manual")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.identifier").value("FLOOD-001"))
                .andExpect(jsonPath("$.event").value("Flood"))
                .andExpect(jsonPath("$.sourceType").value("MANUAL"))
                .andExpect(jsonPath("$.sourceCode").value("manual-adapter"))
                .andExpect(jsonPath("$.areas.length()").value(1))
                .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(responseJson).get("id").asText();

        mockMvc.perform(get("/api/v1/alerts/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identifier").value("FLOOD-001"))
                .andExpect(jsonPath("$.headline").value("Flood warning for district X"));
    }

    @Test
    void duplicateManualAlertIsRejected() throws Exception {
        String body = objectMapper.writeValueAsString(validManualAlert("DUP-001", Instant.now().plus(6, ChronoUnit.HOURS)));
        mockMvc.perform(post("/api/v1/alerts/manual")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/alerts/manual")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Duplicate")));
    }

    @Test
    void invalidManualAlertIsRejected() throws Exception {
        String body = "{\"identifier\":\"\",\"sender\":\"\",\"event\":\"\",\"urgency\":null,"
                + "\"severity\":null,\"certainty\":null,\"effectiveTime\":null,\"expiryTime\":null,"
                + "\"headline\":\"\",\"language\":\"\"}";
        mockMvc.perform(post("/api/v1/alerts/manual")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void expiredAlertIsReportedAsExpired() throws Exception {
        // Create an alert whose entire timeline is in the past (effective <= onset <= expiry).
        Instant effective = Instant.now().minus(4, ChronoUnit.HOURS);
        Instant onset = Instant.now().minus(3, ChronoUnit.HOURS);
        Instant expiry = Instant.now().minus(1, ChronoUnit.HOURS);
        ManualAlertRequest req = new ManualAlertRequest(
                "EXPIRED-001",
                "test-admin@example.gov.in",
                "Flood",
                "Met",
                "Public",
                Urgency.PAST,
                Severity.SEVERE,
                Certainty.OBSERVED,
                effective,
                onset,
                expiry,
                "Past flood warning",
                "A flood warning that has since expired.",
                "Follow official guidance.",
                "en-IN",
                List.of()
        );
        String body = objectMapper.writeValueAsString(req);

        String responseJson = mockMvc.perform(post("/api/v1/alerts/manual")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(responseJson).get("id").asText();
        // The read model computes `expired` from expiry time.
        mockMvc.perform(get("/api/v1/alerts/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expired").value(true));
    }

    @Test
    void ingestValidCapXml() throws Exception {
        String cap = """
                <?xml version="1.0" encoding="UTF-8"?>
                <alert xmlns="urn:oasis:names:tc:emergency:cap:1.2">
                  <identifier>CAP-FLOOD-001</identifier>
                  <sender>cap-sender@example.gov.in</sender>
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
                      <areaDesc>District X</areaDesc>
                      <circle>25.25,85.25 10</circle>
                    </area>
                  </info>
                </alert>
                """;
        mockMvc.perform(post("/api/v1/alerts/cap")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_XML)
                        .content(cap))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.identifier").value("CAP-FLOOD-001"))
                .andExpect(jsonPath("$.sourceType").value("CAP_XML"))
                .andExpect(jsonPath("$.sourceCode").value("cap-xml-adapter"))
                .andExpect(jsonPath("$.event").value("Flood"))
                .andExpect(jsonPath("$.areas.length()").value(1));
    }

    @Test
    void rejectMalformedCapXml() throws Exception {
        String malformed = "<alert><identifier>broken</alert>";
        mockMvc.perform(post("/api/v1/alerts/cap")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_XML)
                        .content(malformed))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void rejectXxeCapXml() throws Exception {
        String xxe = "<?xml version=\"1.0\"?>"
                + "<!DOCTYPE foo [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]>"
                + "<alert><identifier>&xxe;</identifier></alert>";
        mockMvc.perform(post("/api/v1/alerts/cap")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_XML)
                        .content(xxe))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void listAlertsReturnsPage() throws Exception {
        mockMvc.perform(get("/api/v1/alerts").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void unknownPathReturnsNotFoundNotServerError() throws Exception {
        mockMvc.perform(get("/api/v1/does-not-exist"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getUnknownAlertReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/alerts/" + java.util.UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateAlertChangesFields() throws Exception {
        String body = objectMapper.writeValueAsString(validManualAlert("UPD-001", Instant.now().plus(6, ChronoUnit.HOURS)));
        String created = mockMvc.perform(post("/api/v1/alerts/manual")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = objectMapper.readTree(created).get("id").asText();

        String updateBody = "{\"headline\":\"Updated headline\",\"description\":\"Updated desc\","
                + "\"instruction\":\"Updated instruction\",\"severity\":\"EXTREME\",\"urgency\":\"IMMEDIATE\","
                + "\"certainty\":\"OBSERVED\",\"effectiveTime\":\"" + Instant.now().minus(1, ChronoUnit.HOURS)
                + "\",\"expiryTime\":\"" + Instant.now().plus(10, ChronoUnit.HOURS) + "\"}";

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .put("/api/v1/alerts/" + id)
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headline").value("Updated headline"))
                .andExpect(jsonPath("$.severity").value("EXTREME"));
    }

    @Test
    void cancelAlertTransitionsToCancelled() throws Exception {
        String body = objectMapper.writeValueAsString(validManualAlert("CAN-001", Instant.now().plus(6, ChronoUnit.HOURS)));
        String created = mockMvc.perform(post("/api/v1/alerts/manual")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = objectMapper.readTree(created).get("id").asText();

        mockMvc.perform(post("/api/v1/alerts/" + id + "/cancel")
                        .header("X-Admin-Api-Key", ADMIN_KEY)
                        .param("reason", "Test cancellation"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void nearbyReturnsSpatialDisabledOnH2Profile() throws Exception {
        // On the H2 test profile there is no PostGIS, so spatialEnabled must be false and
        // matches empty — proving H2 does not falsely report spatial capability.
        mockMvc.perform(get("/api/v1/alerts/nearby").param("latitude", "25.25").param("longitude", "85.25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spatialEnabled").value(false))
                .andExpect(jsonPath("$.matchCount").value(0));
    }

    @Test
    void nearbyRejectsInvalidLatitude() throws Exception {
        mockMvc.perform(get("/api/v1/alerts/nearby").param("latitude", "91.0").param("longitude", "85.25"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void geoMatchPostReturnsSpatialDisabledOnH2Profile() throws Exception {
        mockMvc.perform(post("/api/v1/alerts/geo/match")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"latitude\":25.25,\"longitude\":85.25}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.spatialEnabled").value(false));
    }
}
