package in.sachetsaarthi.voice.api;

import in.sachetsaarthi.voice.application.VoiceConversationService;
import in.sachetsaarthi.voice.asr.SpeechRecognitionService;
import in.sachetsaarthi.voice.domain.SpeechSynthesisResult;
import in.sachetsaarthi.voice.domain.TranscriptionResult;
import in.sachetsaarthi.voice.dto.SpeakRequest;
import in.sachetsaarthi.voice.dto.TranscriptionResponse;
import in.sachetsaarthi.voice.dto.VoiceMessageResponse;
import in.sachetsaarthi.voice.exception.InvalidAudioException;
import in.sachetsaarthi.voice.tts.TextToSpeechService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * REST API for speech-to-text, text-to-speech, and full voice-first dialogue sessions.
 */
@RestController
@RequestMapping("/api/v1/voice")
@Tag(name = "Voice Engine", description = "Speech-to-Text (ASR), Text-to-Speech (TTS), and Voice Conversation APIs")
public class VoiceController {

    private final SpeechRecognitionService speechRecognitionService;
    private final TextToSpeechService textToSpeechService;
    private final VoiceConversationService voiceConversationService;

    public VoiceController(
            SpeechRecognitionService speechRecognitionService,
            TextToSpeechService textToSpeechService,
            VoiceConversationService voiceConversationService
    ) {
        this.speechRecognitionService = speechRecognitionService;
        this.textToSpeechService = textToSpeechService;
        this.voiceConversationService = voiceConversationService;
    }

    @PostMapping(value = "/transcribe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Transcribe citizen audio speech to text")
    public ResponseEntity<TranscriptionResponse> transcribe(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "language", required = false) String languageHint
    ) {
        try {
            byte[] bytes = file.getBytes();
            TranscriptionResult tr = speechRecognitionService.transcribe(
                    bytes, file.getOriginalFilename(), file.getContentType(), languageHint
            );
            return ResponseEntity.ok(new TranscriptionResponse(
                    tr.text(), tr.language(), tr.confidence(), tr.latencyMs(), tr.lowConfidence(), tr.provider()
            ));
        } catch (IOException e) {
            throw new InvalidAudioException("Could not read uploaded audio file: " + e.getMessage());
        }
    }

    @PostMapping(value = "/speak", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Synthesize emergency text response to playable audio")
    public ResponseEntity<byte[]> speak(@Valid @RequestBody SpeakRequest request) {
        SpeechSynthesisResult res = textToSpeechService.synthesize(
                request.text(), request.language(), request.speed()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.valueOf(res.mimeType()));
        headers.setContentLength(res.sizeBytes());
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"response.wav\"");

        return new ResponseEntity<>(res.audioData(), headers, HttpStatus.OK);
    }

    @PostMapping(value = "/conversations/{conversationId}/messages", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Execute an end-to-end voice conversation turn")
    public ResponseEntity<VoiceMessageResponse> processVoiceMessage(
            @PathVariable UUID conversationId,
            @RequestHeader("X-Conversation-Token") String token,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "language", required = false) String language,
            @RequestParam(value = "languageHint", required = false) String languageHint,
            @RequestParam(value = "speed", required = false) Double speed
    ) {
        try {
            String effectiveLang = (language != null && !language.isBlank()) ? language : languageHint;
            byte[] bytes = file.getBytes();
            VoiceMessageResponse response = voiceConversationService.processVoiceTurn(
                    conversationId, token, bytes, file.getOriginalFilename(),
                    file.getContentType(), effectiveLang, speed
            );
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            throw new InvalidAudioException("Could not read uploaded audio file: " + e.getMessage());
        }
    }
}
