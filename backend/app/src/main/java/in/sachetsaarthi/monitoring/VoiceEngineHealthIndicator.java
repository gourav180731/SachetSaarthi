package in.sachetsaarthi.monitoring;

import in.sachetsaarthi.voice.asr.SpeechRecognitionService;
import in.sachetsaarthi.voice.tts.TextToSpeechService;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom Actuator health indicator monitoring Whisper ASR and Piper/Local TTS voice pipelines.
 */
@Component
public class VoiceEngineHealthIndicator implements HealthIndicator {

    private final SpeechRecognitionService asrService;
    private final TextToSpeechService ttsService;

    public VoiceEngineHealthIndicator(SpeechRecognitionService asrService, TextToSpeechService ttsService) {
        this.asrService = asrService;
        this.ttsService = ttsService;
    }

    @Override
    public Health health() {
        boolean asrReady = asrService != null;
        boolean ttsReady = ttsService != null;

        if (asrReady && ttsReady) {
            return Health.up()
                    .withDetail("asrProvider", asrService.getActiveProviderName())
                    .withDetail("ttsProvider", ttsService.getActiveProviderName())
                    .withDetail("supportedFormats", "WAV, MP3, OGG, WEBM")
                    .build();
        }
        return Health.down()
                .withDetail("asrReady", asrReady)
                .withDetail("ttsReady", ttsReady)
                .build();
    }
}
