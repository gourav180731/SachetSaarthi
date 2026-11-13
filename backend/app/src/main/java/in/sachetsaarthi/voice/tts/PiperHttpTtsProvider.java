package in.sachetsaarthi.voice.tts;

import in.sachetsaarthi.voice.config.VoiceProperties;
import in.sachetsaarthi.voice.domain.SpeechSynthesisResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

/**
 * Connects to a local Piper TTS speech synthesis server.
 */
@Component
public class PiperHttpTtsProvider implements TtsProvider {

    private static final Logger log = LoggerFactory.getLogger(PiperHttpTtsProvider.class);

    private final VoiceProperties properties;
    private final RestClient restClient;

    public PiperHttpTtsProvider(VoiceProperties properties) {
        this.properties = properties;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(properties.getTts().getTimeoutSeconds()));
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    public String getProviderName() {
        return "piper-http";
    }

    @Override
    public boolean isAvailable() {
        try {
            URI uri = URI.create(properties.getTts().getPiperEndpoint());
            String baseUri = uri.getScheme() + "://" + uri.getAuthority() + "/";
            restClient.get().uri(baseUri).retrieve().toBodilessEntity();
            return true;
        } catch (Exception e) {
            log.debug("Piper HTTP TTS endpoint probe failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public SpeechSynthesisResult synthesize(String text, String language, double speed) {
        long start = System.currentTimeMillis();
        try {
            byte[] wavBytes = restClient.post()
                    .uri(properties.getTts().getPiperEndpoint())
                    .contentType(MediaType.TEXT_PLAIN)
                    .accept(MediaType.valueOf("audio/wav"))
                    .body(text)
                    .retrieve()
                    .body(byte[].class);

            long latency = System.currentTimeMillis() - start;
            if (wavBytes != null && wavBytes.length > 0) {
                return new SpeechSynthesisResult(wavBytes, "audio/wav", latency, text, getProviderName());
            }
        } catch (Exception e) {
            log.warn("Piper TTS remote invocation failed: {}", e.getMessage());
        }

        return null;
    }
}
