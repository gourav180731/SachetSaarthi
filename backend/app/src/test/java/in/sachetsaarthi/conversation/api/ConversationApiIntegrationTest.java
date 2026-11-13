package in.sachetsaarthi.conversation.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import in.sachetsaarthi.ai.llm.LlmModelDescriptor;
import in.sachetsaarthi.ai.llm.LlmResponse;
import in.sachetsaarthi.ai.llm.LlmService;
import in.sachetsaarthi.conversation.application.ConversationOwnershipService;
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

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConversationApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LlmService llmService;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());

    @BeforeEach
    void setUp() {
        when(llmService.isAvailable()).thenReturn(true);
        when(llmService.descriptor()).thenReturn(new LlmModelDescriptor("ollama", "qwen2.5:3b", "local"));
        when(llmService.generate(any()))
                .thenReturn(new LlmResponse(true, "Stay calm and follow official guidance.", "ollama", "qwen2.5:3b", null, Map.of()));
    }

    @Test
    @DisplayName("Creates new conversation session and returns 201 Created with ownership token")
    void createConversationReturnsCreated() throws Exception {
        mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preferredLanguage\":\"hi\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.conversationId", notNullValue()))
                .andExpect(jsonPath("$.sessionToken", notNullValue()))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.preferredLanguage", is("hi")));
    }

    @Test
    @DisplayName("Sends message and returns 200 OK with grounded answer")
    void sendMessageReturnsGroundedAnswer() throws Exception {
        // 1. Create conversation
        MvcResult createResult = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preferredLanguage\":\"en\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> map = objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class);
        String convId = (String) map.get("conversationId");
        String token = (String) map.get("sessionToken");

        // 2. Send message
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"What should I do during a flood?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId", is(convId)))
                .andExpect(jsonPath("$.sequenceNumber", is(2))) // seq 1 is user msg, seq 2 is assistant
                .andExpect(jsonPath("$.answer", notNullValue()))
                .andExpect(jsonPath("$.conversationStatus", is("ACTIVE")));
    }

    @Test
    @DisplayName("Rejects message sending when ownership token is missing")
    void rejectsMessageWithoutToken() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> map = objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class);
        String convId = (String) map.get("conversationId");

        // Send message without header
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Hello\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Rejects message sending when ownership token is invalid")
    void rejectsMessageWithInvalidToken() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();

        Map<?, ?> map = objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class);
        String convId = (String) map.get("conversationId");

        // Send message with bogus token
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, "invalid-token-12345")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Hello\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Enforces cross-session security: User A token cannot read User B's conversation")
    void crossSessionIsolationEnforced() throws Exception {
        // Create Conversation A (User A)
        MvcResult resA = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        String convIdA = (String) objectMapper.readValue(resA.getResponse().getContentAsString(), Map.class).get("conversationId");
        String tokenA = (String) objectMapper.readValue(resA.getResponse().getContentAsString(), Map.class).get("sessionToken");

        // Create Conversation B (User B)
        MvcResult resB = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        String convIdB = (String) objectMapper.readValue(resB.getResponse().getContentAsString(), Map.class).get("conversationId");
        String tokenB = (String) objectMapper.readValue(resB.getResponse().getContentAsString(), Map.class).get("sessionToken");

        // User A attempts to read Conversation B using Token A -> 403 Forbidden
        mockMvc.perform(get("/api/v1/conversations/" + convIdB + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, tokenA))
                .andExpect(status().isForbidden());

        // User B attempts to access Conversation A using Token B -> 403 Forbidden
        mockMvc.perform(get("/api/v1/conversations/" + convIdA)
                        .header(ConversationOwnershipService.TOKEN_HEADER, tokenB))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Retrieves message history and verifies sequence ordering")
    void retrievesMessageHistory() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        String convId = (String) objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class).get("conversationId");
        String token = (String) objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class).get("sessionToken");

        // Send two turns
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Question 1\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Question 2\"}"))
                .andExpect(status().isOk());

        // Retrieve messages (should have 4 messages: user1, asst1, user2, asst2)
        mockMvc.perform(get("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(4)))
                .andExpect(jsonPath("$.content[0].role", is("USER")))
                .andExpect(jsonPath("$.content[1].role", is("ASSISTANT")))
                .andExpect(jsonPath("$.content[2].role", is("USER")))
                .andExpect(jsonPath("$.content[3].role", is("ASSISTANT")));
    }

    @Test
    @DisplayName("Updates conversation language via PATCH")
    void updatesLanguage() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preferredLanguage\":\"en\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String convId = (String) objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class).get("conversationId");
        String token = (String) objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class).get("sessionToken");

        mockMvc.perform(patch("/api/v1/conversations/" + convId + "/language")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preferredLanguage\":\"mai\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferredLanguage", is("mai")));
    }

    @Test
    @DisplayName("Closes conversation and rejects subsequent messages with 409 Conflict")
    void closesConversationAndRejectsSubsequentMessages() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        String convId = (String) objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class).get("conversationId");
        String token = (String) objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class).get("sessionToken");

        // Close session
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/close")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CLOSED")));

        // Attempt to send message to closed session
        mockMvc.perform(post("/api/v1/conversations/" + convId + "/messages")
                        .header(ConversationOwnershipService.TOKEN_HEADER, token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Can I still talk?\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Deletes conversation session and history with 204 No Content")
    void deletesConversation() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/v1/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        String convId = (String) objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class).get("conversationId");
        String token = (String) objectMapper.readValue(createResult.getResponse().getContentAsString(), Map.class).get("sessionToken");

        // Delete session
        mockMvc.perform(delete("/api/v1/conversations/" + convId)
                        .header(ConversationOwnershipService.TOKEN_HEADER, token))
                .andExpect(status().isNoContent());

        // Subsequent lookup -> 404 Not Found
        mockMvc.perform(get("/api/v1/conversations/" + convId)
                        .header(ConversationOwnershipService.TOKEN_HEADER, token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Backward compatibility: single-turn /api/v1/ai/ask continues working cleanly")
    void singleTurnAskEndpointStillWorks() throws Exception {
        mockMvc.perform(post("/api/v1/ai/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What should I do during an earthquake?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer", notNullValue()))
                .andExpect(jsonPath("$.status", is("ANSWERED")));
    }
}
