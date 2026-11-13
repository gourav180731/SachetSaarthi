package in.sachetsaarthi.monitoring;

import in.sachetsaarthi.ai.llm.LlmModelDescriptor;
import in.sachetsaarthi.ai.llm.LlmService;
import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentRepository;
import in.sachetsaarthi.voice.asr.SpeechRecognitionService;
import in.sachetsaarthi.voice.tts.TextToSpeechService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.Status;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SystemHealthIndicatorTest {

    @Mock
    private LlmService llmService;
    @Mock
    private SpeechRecognitionService asrService;
    @Mock
    private TextToSpeechService ttsService;
    @Mock
    private KnowledgeDocumentRepository documentRepository;

    @Test
    @DisplayName("AiInferenceHealthIndicator returns UP when AI provider is available")
    void testAiHealthIndicatorUp() {
        when(llmService.isAvailable()).thenReturn(true);
        when(llmService.descriptor()).thenReturn(new LlmModelDescriptor("ollama", "qwen2.5:3b", "local"));

        AiInferenceHealthIndicator indicator = new AiInferenceHealthIndicator(llmService);
        Health health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("provider", "ollama");
        assertThat(health.getDetails()).containsEntry("model", "qwen2.5:3b");
    }

    @Test
    @DisplayName("AiInferenceHealthIndicator returns DOWN when AI provider is unreachable")
    void testAiHealthIndicatorDown() {
        when(llmService.isAvailable()).thenReturn(false);
        when(llmService.descriptor()).thenReturn(new LlmModelDescriptor("ollama", "qwen2.5:3b", "local"));

        AiInferenceHealthIndicator indicator = new AiInferenceHealthIndicator(llmService);
        Health health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails()).containsKey("reason");
    }

    @Test
    @DisplayName("VoiceEngineHealthIndicator returns UP with ASR and TTS provider info")
    void testVoiceEngineHealthUp() {
        when(asrService.getActiveProviderName()).thenReturn("whisper-http");
        when(ttsService.getActiveProviderName()).thenReturn("piper-http");

        VoiceEngineHealthIndicator indicator = new VoiceEngineHealthIndicator(asrService, ttsService);
        Health health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("asrProvider", "whisper-http");
        assertThat(health.getDetails()).containsEntry("ttsProvider", "piper-http");
    }

    @Test
    @DisplayName("KnowledgeStoreHealthIndicator reports document counts")
    void testKnowledgeStoreHealthUp() {
        when(documentRepository.count()).thenReturn(25L);
        when(documentRepository.findByApprovalStatus(eq(ApprovalStatus.APPROVED), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        KnowledgeStoreHealthIndicator indicator = new KnowledgeStoreHealthIndicator(documentRepository);
        Health health = indicator.health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("totalDocuments", 25L);
    }
}
