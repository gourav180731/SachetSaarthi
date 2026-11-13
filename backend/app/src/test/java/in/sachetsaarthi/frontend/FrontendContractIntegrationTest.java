package in.sachetsaarthi.frontend;

import in.sachetsaarthi.ai.llm.LlmResponse;
import in.sachetsaarthi.ai.llm.LlmService;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.dto.ManualAlertRequest;
import in.sachetsaarthi.alerts.service.AlertService;
import in.sachetsaarthi.alerts.service.AlertLifecycleService;
import in.sachetsaarthi.conversation.application.ConversationService;
import in.sachetsaarthi.conversation.dto.CreateConversationRequest;
import in.sachetsaarthi.conversation.dto.CreateConversationResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end integration tests verifying every contract between the citizen PWA /
 * admin dashboard and the Spring Boot backend REST endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FrontendContractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private in.sachetsaarthi.alerts.repository.AlertRepository alertRepository;

    @Autowired
    private AlertService alertService;

    @Autowired
    private ConversationService conversationService;

    @MockitoBean
    private LlmService llmService;

    @Test
    @DisplayName("Active alert retrieval contracts: /api/v1/alerts/active and /api/v1/alerts?status=ACTIVE")
    void testActiveAlertContracts() throws Exception {
        // Create an active test alert
        String identifier = "ALERT-TEST-" + UUID.randomUUID().toString().substring(0, 8);
        var created = alertService.createManualAlert(new ManualAlertRequest(
                identifier,
                "ndma@gov.in",
                "Flood",
                "MET",
                "PUBLIC",
                in.sachetsaarthi.alerts.domain.Urgency.IMMEDIATE,
                in.sachetsaarthi.alerts.domain.Severity.SEVERE,
                in.sachetsaarthi.alerts.domain.Certainty.OBSERVED,
                Instant.now().minusSeconds(3600),
                null,
                Instant.now().plusSeconds(86400),
                "Flood Surge in Lowlands",
                "Immediate evacuation recommended for riverbank residents.",
                "Seek higher ground immediately.",
                "en",
                List.of(new ManualAlertRequest.AreaRequest("Patna Riverbank", List.of(), null))
        ), "test-admin");

        var alert = alertRepository.findById(created.id()).orElseThrow();
        alert.setStatus(AlertStatus.ACTIVE);
        alertRepository.save(alert);

        // 1. Contract /api/v1/alerts/active returns list
        mockMvc.perform(get("/api/v1/alerts/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].event").isNotEmpty())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        // 2. Contract /api/v1/alerts?status=ACTIVE returns page with content
        mockMvc.perform(get("/api/v1/alerts").param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].status").value("ACTIVE"));
    }

    @Test
    @DisplayName("Conversation creation contract: supports alertId and anonymous session token")
    void testConversationCreationContract() throws Exception {
        UUID alertId = UUID.randomUUID();
        String json = """
                {
                  "preferredLanguage": "hi",
                  "alertId": "%s"
                }
                """.formatted(alertId);

        mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.conversationId").isNotEmpty())
                .andExpect(jsonPath("$.sessionToken").isNotEmpty())
                .andExpect(jsonPath("$.preferredLanguage").value("hi"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("Voice conversation turn contract: supports both language and languageHint parameters")
    void testVoiceConversationParameterBinding() throws Exception {
        when(llmService.generate(any())).thenReturn(
                new LlmResponse(true, "सुरक्षित ऊंचे स्थान पर जाएं।", "mock-provider", "mock-model", null, Map.of())
        );

        CreateConversationResponse session = conversationService.createConversation(
                new CreateConversationRequest("hi", null, null)
        );

        // Standard minimal WAV audio bytes
        byte[] wavBytes = new byte[]{
                'R', 'I', 'F', 'F', 36, 0, 0, 0, 'W', 'A', 'V', 'E',
                'f', 'm', 't', ' ', 16, 0, 0, 0, 1, 0, 1, 0,
                0x44, (byte) 0xAC, 0, 0, (byte) 0x88, 0x58, 1, 0, 2, 0, 16, 0,
                'd', 'a', 't', 'a', 0, 0, 0, 0
        };

        MockMultipartFile audioFile = new MockMultipartFile(
                "file", "query.wav", "audio/wav", wavBytes
        );

        // Test with 'language' parameter
        mockMvc.perform(multipart("/api/v1/voice/conversations/{id}/messages", session.conversationId())
                        .file(audioFile)
                        .param("language", "hi")
                        .header("X-Conversation-Token", session.sessionToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transcribedQuestion").isNotEmpty())
                .andExpect(jsonPath("$.textResponse").isNotEmpty())
                .andExpect(jsonPath("$.audioBase64").isNotEmpty());

        // Test with 'languageHint' parameter (backward compatibility)
        mockMvc.perform(multipart("/api/v1/voice/conversations/{id}/messages", session.conversationId())
                        .file(audioFile)
                        .param("languageHint", "hi")
                        .header("X-Conversation-Token", session.sessionToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transcribedQuestion").isNotEmpty());
    }

    @Test
    @DisplayName("TTS contract: POST /api/v1/voice/speak returns raw binary audio/wav payload")
    void testTtsBinaryAudioContract() throws Exception {
        String speakJson = """
                {
                  "text": "बाढ़ के दौरान सुरक्षित रहें और 112 पर संपर्क करें।",
                  "language": "hi",
                  "speed": 1.0
                }
                """;

        var result = mockMvc.perform(post("/api/v1/voice/speak")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(speakJson))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "audio/wav"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("response.wav")))
                .andReturn();

        byte[] audioData = result.getResponse().getContentAsByteArray();
        assertThat(audioData).isNotNull().isNotEmpty();
        assertThat(audioData[0]).isEqualTo((byte) 'R');
        assertThat(audioData[1]).isEqualTo((byte) 'I');
        assertThat(audioData[2]).isEqualTo((byte) 'F');
        assertThat(audioData[3]).isEqualTo((byte) 'F');
    }

    @Test
    @DisplayName("Push notification contract: POST /api/v1/notifications/subscribe")
    void testPushNotificationSubscriptionContract() throws Exception {
        String subJson = """
                {
                  "endpoint": "https://push.example.gov/sub-frontend-test",
                  "p256dhKey": "BNcRdreALRFXTkOOUHK1EtK2wtaz5Ry4YfYCA_",
                  "authSecret": "tBHItJI5svbpez7KI4CCXg",
                  "preferredLanguage": "hi"
                }
                """;

        mockMvc.perform(post("/api/v1/notifications/subscribe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(subJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBSCRIBED"))
                .andExpect(jsonPath("$.totalSubscribers").isNumber());
    }

    @Test
    @DisplayName("Admin authentication & session flow: login, authorized access, and logout")
    void testAdminAuthAndSessionLifecycle() throws Exception {
        // 1. Invalid login attempt
        mockMvc.perform(post("/api/v1/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"admin\", \"password\": \"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.authenticated").value(false));

        // 2. Valid login attempt
        var loginResult = mockMvc.perform(post("/api/v1/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"admin\", \"password\": \"test-admin-key\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("SUPER_ADMIN"))
                .andReturn();

        String responseBody = loginResult.getResponse().getContentAsString();
        String token = responseBody.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");

        // 3. Status check with token
        mockMvc.perform(get("/api/v1/admin/auth/status")
                        .header("X-Admin-Api-Key", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticated").value(true))
                .andExpect(jsonPath("$.username").value("admin"));

        // 4. Access protected admin dashboard metrics with issued session token
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Api-Key", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.systemHealthStatus").isNotEmpty());

        // 5. Logout
        mockMvc.perform(post("/api/v1/admin/auth/logout")
                        .header("X-Admin-Api-Key", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOGGED_OUT"));

        // 6. Access after logout is rejected
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Api-Key", token))
                .andExpect(status().isForbidden());
    }
}
