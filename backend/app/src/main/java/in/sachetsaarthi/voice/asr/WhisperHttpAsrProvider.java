package in.sachetsaarthi.voice.asr;

import in.sachetsaarthi.voice.config.VoiceProperties;
import in.sachetsaarthi.voice.domain.AudioFormat;
import in.sachetsaarthi.voice.domain.TranscriptionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.time.Duration;
import java.util.Map;

/**
 * Connects to a local Faster-Whisper, Whisper.cpp, or OpenAI-compatible local ASR daemon.
 */
@Component
public class WhisperHttpAsrProvider implements AsrProvider {

    private static final Logger log = LoggerFactory.getLogger(WhisperHttpAsrProvider.class);

    private final VoiceProperties properties;
    private final RestClient restClient;

    public WhisperHttpAsrProvider(VoiceProperties properties) {
        this.properties = properties;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(3));
        requestFactory.setReadTimeout(Duration.ofSeconds(properties.getAsr().getTimeoutSeconds()));
        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public String getProviderName() {
        return "whisper-http";
    }

    @Override
    public boolean isAvailable() {
        try {
            String endpoint = properties.getAsr().getWhisperEndpoint();
            URI uri = URI.create(endpoint);
            // Probe root host or endpoint
            String baseUri = uri.getScheme() + "://" + uri.getAuthority() + "/";
            restClient.get().uri(baseUri).retrieve().toBodilessEntity();
            return true;
        } catch (Exception e) {
            log.debug("Whisper HTTP ASR endpoint probe failed: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public TranscriptionResult transcribe(byte[] audioData, AudioFormat format, String languageHint) {
        long start = System.currentTimeMillis();
        try {
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new NamedByteArrayResource(audioData, "audio." + format.getExtension()));
            body.add("model", properties.getAsr().getDefaultModel());
            if (languageHint != null && !languageHint.isBlank() && !"auto".equalsIgnoreCase(languageHint)) {
                body.add("language", languageHint);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri(properties.getAsr().getWhisperEndpoint())
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            long latency = System.currentTimeMillis() - start;
            if (response != null && response.containsKey("text")) {
                String text = (String) response.get("text");
                String lang = (String) response.getOrDefault("language", languageHint != null ? languageHint : "hi");
                double confidence = response.containsKey("confidence") ? ((Number) response.get("confidence")).doubleValue() : 0.88;
                boolean lowConfidence = confidence < properties.getMinConfidenceThreshold();
                return new TranscriptionResult(text.trim(), lang, confidence, latency, lowConfidence, getProviderName());
            }
        } catch (Exception e) {
            log.warn("Whisper ASR remote invocation failed: {}", e.getMessage());
        }

        return TranscriptionResult.empty(getProviderName());
    }

    private static class NamedByteArrayResource extends ByteArrayResource {
        private final String filename;

        public NamedByteArrayResource(byte[] byteArray, String filename) {
            super(byteArray);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return filename;
        }
    }
}
