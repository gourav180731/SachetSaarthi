package in.sachetsaarthi.voice.asr;

import in.sachetsaarthi.voice.config.VoiceProperties;
import in.sachetsaarthi.voice.domain.AudioFormat;
import in.sachetsaarthi.voice.domain.TranscriptionResult;
import in.sachetsaarthi.voice.validation.AudioValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * High-level speech recognition service coordinating validation, provider selection,
 * fallback routing, and Devanagari script preservation.
 */
@Service
public class SpeechRecognitionService {

    private static final Logger log = LoggerFactory.getLogger(SpeechRecognitionService.class);

    private final AudioValidationService validationService;
    private final VoiceProperties properties;
    private final List<AsrProvider> providers;

    public SpeechRecognitionService(
            AudioValidationService validationService,
            VoiceProperties properties,
            List<AsrProvider> providers
    ) {
        this.validationService = validationService;
        this.properties = properties;
        this.providers = providers;
    }

    public TranscriptionResult transcribe(byte[] audioBytes, String filename, String declaredMime, String languageHint) {
        // 1. Validate audio format, size, and magic bytes
        AudioFormat format = validationService.validate(audioBytes, filename, declaredMime);

        // 2. Select appropriate ASR provider
        AsrProvider provider = resolveProvider();
        log.info("Transcribing audio using provider '{}', format={}, hint='{}', sizeBytes={}",
                provider.getProviderName(), format, languageHint, audioBytes.length);

        // 3. Execute transcription
        TranscriptionResult result = provider.transcribe(audioBytes, format, languageHint);

        // 4. Fallback if primary returned empty result
        if ((result == null || result.text().isBlank()) && !(provider instanceof LocalFallbackAsrProvider)) {
            log.warn("Primary ASR provider '{}' produced empty transcript. Engaging fallback ASR provider.", provider.getProviderName());
            AsrProvider fallback = providers.stream()
                    .filter(p -> p instanceof LocalFallbackAsrProvider)
                    .findFirst()
                    .orElse(null);
            if (fallback != null) {
                result = fallback.transcribe(audioBytes, format, languageHint);
            }
        }

        return result != null ? result : TranscriptionResult.empty("none");
    }

    public String getActiveProviderName() {
        return resolveProvider().getProviderName();
    }

    private AsrProvider resolveProvider() {
        String configured = properties.getAsr().getProvider();
        for (AsrProvider p : providers) {
            if (p.getProviderName().equalsIgnoreCase(configured) && p.isAvailable()) {
                return p;
            }
        }
        // If configured not available, prefer whisper-http if available, else local-fallback
        return providers.stream()
                .filter(AsrProvider::isAvailable)
                .findFirst()
                .orElseGet(() -> new LocalFallbackAsrProvider());
    }
}
