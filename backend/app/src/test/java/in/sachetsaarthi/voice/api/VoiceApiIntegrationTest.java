package in.sachetsaarthi.voice.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import in.sachetsaarthi.conversation.application.ConversationService;
import in.sachetsaarthi.conversation.domain.ConversationStatus;
import in.sachetsaarthi.conversation.dto.ConversationMessageResponse;
import in.sachetsaarthi.voice.dto.SpeakRequest;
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
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VoiceApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConversationService conversationService;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private byte[] createSampleWav() {
        byte[] wav = new byte[44];
        wav[0] = 'R'; wav[1] = 'I'; wav[2] = 'F'; wav[3] = 'F';
        wav[8] = 'W'; wav[9] = 'A'; wav[10] = 'V'; wav[11] = 'E';
        return wav;
    }

    @Test
    @DisplayName("POST /api/v1/voice/transcribe transcribes valid audio file")
    void transcribesAudio() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "query.wav", "audio/wav", createSampleWav()
        );

        mockMvc.perform(multipart("/api/v1/voice/transcribe")
                        .file(file)
                        .param("language", "hi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").isNotEmpty())
                .andExpect(jsonPath("$.language").value("hi"))
                .andExpect(jsonPath("$.confidence").isNumber());
    }

    @Test
    @DisplayName("POST /api/v1/voice/speak synthesizes audio response")
    void synthesizesAudio() throws Exception {
        SpeakRequest req = new SpeakRequest(
                "बाढ़ के समय शांत रहें और सुरक्षित ऊंचे स्थान पर जाएं।",
                "hi",
                1.0
        );

        mockMvc.perform(post("/api/v1/voice/speak")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "audio/wav"))
                .andExpect(content().contentType("audio/wav"));
    }

    @Test
    @DisplayName("POST /api/v1/voice/conversations/{id}/messages executes end-to-end voice turn")
    void executesVoiceConversationTurn() throws Exception {
        UUID convId = UUID.randomUUID();
        UUID msgId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile(
                "file", "voice.wav", "audio/wav", createSampleWav()
        );

        ConversationMessageResponse msgResp = new ConversationMessageResponse(
                convId, msgId, 2,
                "सुरक्षित स्थान पर जाएं और बिजली बंद कर दें।",
                "hi", "FLOOD_GUIDANCE", "ANSWERED",
                null, List.of(), List.of(),
                ConversationStatus.ACTIVE, Instant.now()
        );

        when(conversationService.sendMessage(eq(convId), eq("secret-token"), any()))
                .thenReturn(msgResp);

        mockMvc.perform(multipart("/api/v1/voice/conversations/{id}/messages", convId)
                        .file(file)
                        .header("X-Conversation-Token", "secret-token")
                        .param("languageHint", "hi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value(convId.toString()))
                .andExpect(jsonPath("$.textResponse").value("सुरक्षित स्थान पर जाएं और बिजली बंद कर दें।"))
                .andExpect(jsonPath("$.audioBase64").isNotEmpty())
                .andExpect(jsonPath("$.audioMimeType").value("audio/wav"))
                .andExpect(jsonPath("$.sequenceNumber").value(2));
    }
}
