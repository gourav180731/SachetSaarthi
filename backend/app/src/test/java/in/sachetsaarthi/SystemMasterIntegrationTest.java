package in.sachetsaarthi;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.sachetsaarthi.accessibility.service.AccessibilityService;
import in.sachetsaarthi.admin.service.AdminDashboardService;
import in.sachetsaarthi.ai.llm.LlmModelDescriptor;
import in.sachetsaarthi.ai.llm.LlmResponse;
import in.sachetsaarthi.ai.llm.LlmService;
import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import in.sachetsaarthi.alerts.dto.ManualAlertRequest;
import in.sachetsaarthi.alerts.service.AlertService;
import in.sachetsaarthi.conversation.application.ConversationService;
import in.sachetsaarthi.conversation.dto.ConversationMessageResponse;
import in.sachetsaarthi.conversation.dto.CreateConversationRequest;
import in.sachetsaarthi.conversation.dto.CreateConversationResponse;
import in.sachetsaarthi.conversation.dto.SendMessageRequest;
import in.sachetsaarthi.notification.domain.CitizenNotification;
import in.sachetsaarthi.notification.domain.NotificationType;
import in.sachetsaarthi.notification.domain.PushSubscriptionRequest;
import in.sachetsaarthi.notification.service.CitizenNotificationService;
import in.sachetsaarthi.offline.domain.OfflineEmergencyPack;
import in.sachetsaarthi.offline.service.OfflineSyncService;
import in.sachetsaarthi.safety.domain.EmergencyCategory;
import in.sachetsaarthi.safety.domain.SafetyEvaluationResult;
import in.sachetsaarthi.safety.EmergencySafetyEngine;
import in.sachetsaarthi.voice.tts.TextSanitizerForSpeech;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Milestone 15 — Master End-to-End System Integration Test.
 *
 * <p>Validates coordinated execution across the entire SachetSaarthi platform:
 * Alert Ingestion -> Knowledge Retrieval -> Safety Engine -> Multi-turn Dialogue ->
 * Speech Sanitization -> Accessibility -> Offline Sync -> Notifications -> Administration.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SystemMasterIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LlmService llmService;

    @Autowired
    private AlertService alertService;

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private EmergencySafetyEngine safetyEngine;

    @Autowired
    private AccessibilityService accessibilityService;

    @Autowired
    private OfflineSyncService offlineSyncService;

    @Autowired
    private CitizenNotificationService notificationService;

    @Autowired
    private AdminDashboardService adminDashboardService;

    @Test
    @DisplayName("Master Journey: Ingest Alert -> Multi-turn RAG -> Safety Check -> Speech Sanitize -> Offline -> Push -> Admin Audit")
    void testMasterEmergencyCitizenJourney() throws Exception {
        when(llmService.isAvailable()).thenReturn(true);
        when(llmService.descriptor()).thenReturn(new LlmModelDescriptor("test-provider", "qwen2.5:3b", "local"));
        when(llmService.generate(any())).thenReturn(new LlmResponse(
                true,
                "तुरंत मुख्य बिजली स्विच बंद करें और किसी ऊंचे स्थान पर जाएं। सहायता हेतु 112 डायल करें। [src:doc-flood-1]",
                "test-provider",
                "qwen2.5:3b",
                null,
                Map.of()
        ));

        // =====================================================================
        // STEP 1: Ingest Official Emergency Alert (Milestone 1, 2)
        // =====================================================================
        ManualAlertRequest alertReq = new ManualAlertRequest(
                "NDMA-FL-2026-99",
                "test-admin@example.gov.in",
                "Flood",
                "Met",
                "Public",
                Urgency.IMMEDIATE,
                Severity.SEVERE,
                Certainty.LIKELY,
                Instant.now(),
                Instant.now().plus(1, ChronoUnit.HOURS),
                Instant.now().plus(24, ChronoUnit.HOURS),
                "Flash Flood Red Alert for Kosi River Basin",
                "Severe rising waters detected. Immediate evacuation from riverbanks required.",
                "Move to designated higher relief shelters immediately.",
                "hi",
                List.of(new ManualAlertRequest.AreaRequest(
                        "North Bihar River Basin",
                        List.of(List.of(85.0, 25.0), List.of(85.5, 25.0), List.of(85.5, 25.5)),
                        new ManualAlertRequest.CircleRequest(25.25, 85.25, 10.0)))
        );
        var createdAlert = alertService.createManualAlert(alertReq, "admin-user");
        assertThat(createdAlert.identifier()).isEqualTo("NDMA-FL-2026-99");
        assertThat(createdAlert.status()).isEqualTo(AlertStatus.DRAFT);

        // =====================================================================
        // STEP 2: Citizen Conversation Session Initiation (Milestone 4, 5)
        // =====================================================================
        CreateConversationResponse session = conversationService.createConversation(
                new CreateConversationRequest("hi", createdAlert.id(), "master-integration-test")
        );
        assertThat(session.conversationId()).isNotNull();
        assertThat(session.sessionToken()).isNotNull();

        // =====================================================================
        // STEP 3: Multi-Turn Conversational Dialogue with Safety Engine (Milestone 5, 6)
        // =====================================================================
        ConversationMessageResponse turn1 = conversationService.sendMessage(
                session.conversationId(),
                session.sessionToken(),
                new SendMessageRequest("बाढ़ का पानी घर में घुस रहा है, मुझे क्या करना चाहिए?", "hi")
        );
        assertThat(turn1.answer()).isNotEmpty();
        assertThat(turn1.answer()).doesNotContain("swim across"); // dangerous advice prohibited

        // Safety Engine Independent Verification
        SafetyEvaluationResult safetyCheck = safetyEngine.evaluate(
                new in.sachetsaarthi.safety.domain.SafetyContext(
                        session.conversationId(),
                        "बाढ़ का पानी घर में घुस रहा है",
                        turn1.answer(),
                        "hi",
                        EmergencyCategory.FLOOD,
                        "ACTIVE",
                        "IMMEDIATE",
                        "SEVERE",
                        List.of("doc-flood-1"),
                        List.of("बाढ़ सुरक्षा"),
                        java.util.Set.of()
                )
        );
        assertThat(safetyCheck.approved()).isTrue();

        // =====================================================================
        // STEP 4: Voice Text Sanitization (Milestone 7)
        // =====================================================================
        TextSanitizerForSpeech sanitizer = new TextSanitizerForSpeech();
        String synthesizedSpeechText = sanitizer.sanitizeForSpeech(turn1.answer());
        assertThat(synthesizedSpeechText).doesNotContain("[src:");
        assertThat(synthesizedSpeechText).doesNotContain("http://");

        // =====================================================================
        // STEP 5: Accessibility & WCAG 2.1 AA Evaluation (Milestone 10)
        // =====================================================================
        var a11yResult = accessibilityService.evaluateText(turn1.answer());
        assertThat(a11yResult.screenReaderSafe()).isTrue();

        // =====================================================================
        // STEP 6: Offline Emergency Pack Synchronization (Milestone 11)
        // =====================================================================
        var floodPack = offlineSyncService.getPack("PACK-FLOOD-V1").orElseThrow();
        assertThat(floodPack.sha256Checksum()).hasSize(64);
        var freshStatus = offlineSyncService.verifyClientPack(
                "PACK-FLOOD-V1",
                floodPack.sha256Checksum(),
                floodPack.generatedAt().plusSeconds(3600)
        );
        assertThat(freshStatus).isEqualTo(OfflineSyncService.PackVerificationStatus.UP_TO_DATE);

        var staleStatus = offlineSyncService.verifyClientPack(
                "PACK-FLOOD-V1",
                floodPack.sha256Checksum(),
                Instant.now()
        );
        assertThat(staleStatus).isEqualTo(OfflineSyncService.PackVerificationStatus.STALE);

        // =====================================================================
        // STEP 7: Citizen Notification & Web Push Dispatch (Milestone 12)
        // =====================================================================
        notificationService.registerSubscription(new PushSubscriptionRequest(
                "https://push.browser.test/sub-e2e", "p256-mock", "auth-mock", "hi"
        ));
        CitizenNotification notif = notificationService.createFromAlert(
                createdAlert.id().toString(),
                "Flood Water Surge Update",
                "River level rising rapidly",
                "SEVERE",
                EmergencyCategory.FLOOD,
                NotificationType.ALERT_UPDATE
        );
        assertThat(notif).isNotNull();
        List<CitizenNotification> activeNotifs = notificationService.getActiveNotifications("hi");
        assertThat(activeNotifs).isNotEmpty();

        // =====================================================================
        // STEP 8: Administrative Operations & Safety Audit (Milestone 13, 14)
        // =====================================================================
        var metrics = adminDashboardService.getMetrics();
        assertThat(metrics.totalAlerts()).isGreaterThan(0);
        assertThat(metrics.activePushSubscribers()).isGreaterThan(0);
        assertThat(metrics.systemHealthStatus()).isEqualTo("HEALTHY");

        // REST API endpoints verification
        mockMvc.perform(get("/api/v1/admin/dashboard/metrics")
                        .header("X-Admin-Api-Key", "test-admin-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.systemHealthStatus").value("HEALTHY"));

        mockMvc.perform(get("/api/v1/offline/manifest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.packs").isArray());
    }
}
