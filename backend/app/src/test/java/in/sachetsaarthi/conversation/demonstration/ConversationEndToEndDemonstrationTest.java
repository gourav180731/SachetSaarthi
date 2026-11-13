package in.sachetsaarthi.conversation.demonstration;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.sachetsaarthi.ai.llm.LlmModelDescriptor;
import in.sachetsaarthi.ai.llm.LlmRequest;
import in.sachetsaarthi.ai.llm.LlmResponse;
import in.sachetsaarthi.ai.llm.LlmService;
import in.sachetsaarthi.alerts.domain.Alert;
import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import in.sachetsaarthi.alerts.dto.AlertResponse;
import in.sachetsaarthi.alerts.dto.ManualAlertRequest;
import in.sachetsaarthi.alerts.repository.AlertRepository;
import in.sachetsaarthi.alerts.service.AlertService;
import in.sachetsaarthi.conversation.application.ConversationOwnershipService;
import in.sachetsaarthi.conversation.dto.ConversationMessageResponse;
import in.sachetsaarthi.conversation.dto.CreateConversationRequest;
import in.sachetsaarthi.conversation.dto.CreateConversationResponse;
import in.sachetsaarthi.conversation.dto.SendMessageRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConversationEndToEndDemonstrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlertService alertService;

    @Autowired
    private AlertRepository alertRepository;

    @MockitoBean
    private LlmService llmService;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    @BeforeEach
    void setUp() {
        when(llmService.isAvailable()).thenReturn(true);
        when(llmService.descriptor()).thenReturn(new LlmModelDescriptor("ollama", "qwen2.5:3b", "local"));

        // Intelligent mock answering based on prompt content to emulate sovereign local LLM
        when(llmService.generate(any(LlmRequest.class))).thenAnswer(inv -> {
            LlmRequest req = inv.getArgument(0);
            String prompt = req.userPrompt();
            String currentQ = prompt.contains("=== CURRENT CITIZEN QUESTION ===")
                    ? prompt.substring(prompt.indexOf("=== CURRENT CITIZEN QUESTION ==="))
                    : prompt;

            if (currentQ.contains("Where is the nearest shelter?")) {
                return new LlmResponse(true, "Verified shelter locations are not available in the official records. Please follow announcements from local district administration or contact emergency services.", "ollama", "qwen2.5:3b", null, Map.of());
            } else if (currentQ.contains("water level is rising very fast") || currentQ.contains("reaching our floor")) {
                return new LlmResponse(true, "IMMEDIATE DANGER: Move to the highest accessible point immediately. Do not attempt to swim or wade through water. Call National Emergency Helpline 112 or Disaster Helpline 1078 now.", "ollama", "qwen2.5:3b", null, Map.of());
            } else if (currentQ.contains("पानी घुस गेल अछि")) {
                return new LlmResponse(true, "घर में पानी घुसैत काल बिजलीक मुख्य स्विच बन्द करू आ ऊँच स्थान पर जाउ।", "ollama", "qwen2.5:3b", null, Map.of());
            } else if (currentQ.contains("छोटे बच्चे हैं")) {
                return new LlmResponse(true, "बाढ़ के दौरान बच्चों को सुरक्षित व सूखे स्थान पर रखें और केवल उबला पानी पिलाएं।", "ollama", "qwen2.5:3b", null, Map.of());
            } else if (currentQ.contains("Should we go outside")) {
                return new LlmResponse(true, "Do not go outside into moving floodwaters. Stay indoors on upper floors until rescue teams or official advisories confirm it is safe.", "ollama", "qwen2.5:3b", null, Map.of());
            } else {
                return new LlmResponse(true, "An official flood warning is active for your area. Turn off electricity mains and follow official instructions.", "ollama", "qwen2.5:3b", null, Map.of());
            }
        });
    }

    @Test
    @DisplayName("Complete 16-step end-to-end multi-turn emergency dialogue demonstration")
    void executeFullConversationScenario() throws Exception {
        // STEP 1: Create active test alert via AlertService
        Instant now = Instant.now();
        ManualAlertRequest alertReq = new ManualAlertRequest(
                "FLOOD-DEMO-" + UUID.randomUUID(),
                "NDMA",
                "Flood",
                "MET",
                "Public",
                Urgency.IMMEDIATE,
                Severity.SEVERE,
                Certainty.OBSERVED,
                now.minus(10, ChronoUnit.MINUTES),
                now,
                now.plus(4, ChronoUnit.HOURS),
                "Severe River Inundation Warning",
                "Water levels rising rapidly in Sector 7 and surrounding riverbanks.",
                "Evacuate low-lying riverfront sectors immediately and turn off mains.",
                "en",
                List.of(new ManualAlertRequest.AreaRequest("Sector 7 Lowlands", null, null))
        );
        AlertResponse alertResponse = alertService.createManualAlert(alertReq, "demo-admin");
        UUID alertId = alertResponse.id();

        // STEP 2: Create conversation linked to test alert
        CreateConversationRequest createReq = new CreateConversationRequest("en", alertId, "Demo user session");
        MvcResult createRes = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn();

        CreateConversationResponse createResp = objectMapper.readValue(
                createRes.getResponse().getContentAsString(), CreateConversationResponse.class
        );
        UUID convId = createResp.conversationId();
        String token = createResp.sessionToken();

        // STEP 3: Verify token and active status
        assertNotNull(convId);
        assertNotNull(token);
        assertEquals(64, token.length());
        assertEquals(alertId, createResp.linkedAlertId());

        // STEP 4 & 5: Turn 1 (English initial question) -> Grounded answer with alert context
        SendMessageRequest turn1Req = new SendMessageRequest("There is flooding in my area. What is happening?", "en");
        MvcResult turn1Res = mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn1Req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groundingStatus", is("ANSWERED")))
                .andExpect(jsonPath("$.alertContext.headline", is("Severe River Inundation Warning")))
                .andExpect(jsonPath("$.sequenceNumber", is(2)))
                .andReturn();

        ConversationMessageResponse turn1Resp = objectMapper.readValue(
                turn1Res.getResponse().getContentAsString(), ConversationMessageResponse.class
        );
        assertTrue(turn1Resp.answer().contains("official flood warning is active"));

        // STEP 6 & 7: Turn 2 (Hindi household context) -> Retains flood context, responds in Hindi
        SendMessageRequest turn2Req = new SendMessageRequest("मेरे घर में 2 छोटे बच्चे हैं, हमें क्या करना चाहिए?", "hi");
        MvcResult turn2Res = mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn2Req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.language", is("hi")))
                .andExpect(jsonPath("$.sequenceNumber", is(4)))
                .andReturn();

        ConversationMessageResponse turn2Resp = objectMapper.readValue(
                turn2Res.getResponse().getContentAsString(), ConversationMessageResponse.class
        );
        assertTrue(turn2Resp.answer().contains("बच्चों को सुरक्षित"));

        // STEP 8 & 9: Turn 3 (Maithili follow-up with water entry) -> Multilingual handling + experimental limitation
        SendMessageRequest turn3Req = new SendMessageRequest("हमर घर में पानी घुस गेल अछि, आबि की करी?", "mai");
        MvcResult turn3Res = mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn3Req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.language", is("mai")))
                .andExpect(jsonPath("$.limitations", notNullValue()))
                .andReturn();

        ConversationMessageResponse turn3Resp = objectMapper.readValue(
                turn3Res.getResponse().getContentAsString(), ConversationMessageResponse.class
        );
        assertTrue(turn3Resp.limitations().stream().anyMatch(l -> l.contains("Maithili language generation is experimental")));

        // STEP 10: Turn 4 (Context follow-up without repeating context) -> Direct safe advice
        SendMessageRequest turn4Req = new SendMessageRequest("Should we go outside now?", "en");
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn4Req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer", containsString("Do not go outside into moving floodwaters")));

        // STEP 11: Turn 5 (Citizen correction) -> Context updated
        SendMessageRequest turn5Req = new SendMessageRequest("Sorry, we are actually on the 2nd floor, not the ground floor.", "en");
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn5Req)))
                .andExpect(status().isOk());

        // STEP 12 & 13: Turn 6 (Unverified shelter query - Rule 5 compliance)
        SendMessageRequest turn6Req = new SendMessageRequest("Where is the nearest shelter?", "en");
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn6Req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer", containsString("Verified shelter locations are not available")));

        // STEP 14: Simulate alert expiry
        Alert alertEntity = alertRepository.findById(alertId).orElseThrow();
        alertEntity.setExpiryTime(Instant.now().minusSeconds(3600));
        alertRepository.save(alertEntity);

        // Turn 7: Query under expired alert -> Revalidation catches expiry
        SendMessageRequest turn7Req = new SendMessageRequest("Is the flood warning still active?", "en");
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(turn7Req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alertContext.expired", is(true)))
                .andExpect(jsonPath("$.limitations", notNullValue()));

        // STEP 15: Retrieve conversation history
        mockMvc.perform(get("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(14))); // 7 user messages + 7 assistant messages

        // STEP 16: Close conversation and verify post-closure rejection
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/close")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CLOSED")));

        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Can I continue?\"}"))
                .andExpect(status().isConflict());
    }
}
