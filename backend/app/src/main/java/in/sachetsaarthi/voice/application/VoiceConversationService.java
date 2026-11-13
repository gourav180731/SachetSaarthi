package in.sachetsaarthi.voice.application;

import in.sachetsaarthi.conversation.application.ConversationService;
import in.sachetsaarthi.conversation.dto.ConversationMessageResponse;
import in.sachetsaarthi.conversation.dto.SendMessageRequest;
import in.sachetsaarthi.voice.asr.SpeechRecognitionService;
import in.sachetsaarthi.voice.domain.SpeechSynthesisResult;
import in.sachetsaarthi.voice.domain.TranscriptionResult;
import in.sachetsaarthi.voice.dto.VoiceMessageResponse;
import in.sachetsaarthi.voice.tts.TextToSpeechService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

/**
 * End-to-end voice conversation pipeline.
 *
 * <p>Flow: Citizen Audio -> Audio Validation -> Speech Recognition -> Conversation Engine
 * (RAG + Safety Validation) -> Text-to-Speech -> Citizen Audio Response.</p>
 */
@Service
public class VoiceConversationService {

    private static final Logger log = LoggerFactory.getLogger(VoiceConversationService.class);

    private final SpeechRecognitionService speechRecognitionService;
    private final ConversationService conversationService;
    private final TextToSpeechService textToSpeechService;

    public VoiceConversationService(
            SpeechRecognitionService speechRecognitionService,
            ConversationService conversationService,
            TextToSpeechService textToSpeechService
    ) {
        this.speechRecognitionService = speechRecognitionService;
        this.conversationService = conversationService;
        this.textToSpeechService = textToSpeechService;
    }

    public VoiceMessageResponse processVoiceTurn(
            UUID conversationId,
            String rawToken,
            byte[] audioBytes,
            String filename,
            String declaredMime,
            String languageHint,
            Double speed
    ) {
        List<String> limitations = new ArrayList<>();

        // 1. Transcribe citizen speech
        TranscriptionResult transcription = speechRecognitionService.transcribe(
                audioBytes, filename, declaredMime, languageHint
        );

        if (transcription.text().isBlank()) {
            return new VoiceMessageResponse(
                    conversationId,
                    "",
                    transcription.language(),
                    0.0,
                    "Speech could not be recognized. Please try speaking again or use text input.",
                    "UNRECOGNIZED_SPEECH",
                    null,
                    null,
                    0L,
                    List.of(),
                    List.of("Audio transcription returned empty text."),
                    0
            );
        }

        if (transcription.lowConfidence()) {
            limitations.add("Low speech recognition confidence. Verify recognized question.");
        }

        // 2. Submit transcribed text into the conversation engine (which runs RAG + Safety Engine)
        SendMessageRequest sendRequest = new SendMessageRequest(
                transcription.text(),
                transcription.language()
        );

        ConversationMessageResponse dialogueResponse = conversationService.sendMessage(
                conversationId, rawToken, sendRequest
        );

        limitations.addAll(dialogueResponse.limitations());

        // 3. Synthesize assistant text response to audio
        SpeechSynthesisResult speechResult = textToSpeechService.synthesize(
                dialogueResponse.answer(),
                dialogueResponse.language(),
                speed
        );

        String audioBase64 = null;
        String audioMime = null;
        long durationMs = 0L;

        if (speechResult != null && speechResult.audioData() != null && speechResult.audioData().length > 0) {
            audioBase64 = Base64.getEncoder().encodeToString(speechResult.audioData());
            audioMime = speechResult.mimeType();
            durationMs = speechResult.durationMs();
        }

        return new VoiceMessageResponse(
                conversationId,
                transcription.text(),
                transcription.language(),
                transcription.confidence(),
                dialogueResponse.answer(),
                dialogueResponse.groundingStatus(),
                audioBase64,
                audioMime,
                durationMs,
                dialogueResponse.sources(),
                limitations,
                dialogueResponse.sequenceNumber()
        );
    }
}
