package in.sachetsaarthi.voice.tts;

import in.sachetsaarthi.voice.config.VoiceProperties;
import in.sachetsaarthi.voice.domain.SpeechSynthesisResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Text-to-Speech synthesis service.
 *
 * <p>Enforces text sanitization to exclude internal metadata, [src:...] citations,
 * and markdown formatting from audio playback.</p>
 */
@Service
public class TextToSpeechService {

    private static final Logger log = LoggerFactory.getLogger(TextToSpeechService.class);

    private final TextSanitizerForSpeech sanitizer;
    private final VoiceProperties properties;
    private final List<TtsProvider> providers;

    public TextToSpeechService(
            TextSanitizerForSpeech sanitizer,
            VoiceProperties properties,
            List<TtsProvider> providers
    ) {
        this.sanitizer = sanitizer;
        this.properties = properties;
        this.providers = providers;
    }

    public SpeechSynthesisResult synthesize(String rawText, String language, Double speed) {
        // 1. Sanitize text for speech (strip citations, URLs, markdown formatting)
        String cleanText = sanitizer.sanitizeForSpeech(rawText);
        if (cleanText.isBlank()) {
            return new SpeechSynthesisResult(new byte[0], "audio/wav", 0L, "", "none");
        }

        double effectiveSpeed = (speed != null && speed > 0.1 && speed < 3.0)
                ? speed : properties.getTts().getDefaultSpeed();

        // 2. Select TTS provider
        TtsProvider provider = resolveProvider();
        log.info("Synthesizing speech: provider='{}', lang='{}', speed={}, textChars={}",
                provider.getProviderName(), language, effectiveSpeed, cleanText.length());

        // 3. Synthesize
        SpeechSynthesisResult result = provider.synthesize(cleanText, language, effectiveSpeed);

        // 4. Fallback if primary returned null/empty
        if (result == null && !(provider instanceof LocalWavTtsProvider)) {
            log.warn("Primary TTS provider '{}' failed. Falling back to LocalWavTtsProvider.", provider.getProviderName());
            TtsProvider fallback = providers.stream()
                    .filter(p -> p instanceof LocalWavTtsProvider)
                    .findFirst()
                    .orElse(null);
            if (fallback != null) {
                result = fallback.synthesize(cleanText, language, effectiveSpeed);
            }
        }

        return result;
    }

    public String getActiveProviderName() {
        return resolveProvider().getProviderName();
    }

    private TtsProvider resolveProvider() {
        String configured = properties.getTts().getProvider();
        for (TtsProvider p : providers) {
            if (p.getProviderName().equalsIgnoreCase(configured) && p.isAvailable()) {
                return p;
            }
        }
        return providers.stream()
                .filter(TtsProvider::isAvailable)
                .findFirst()
                .orElseGet(() -> new LocalWavTtsProvider());
    }
}
