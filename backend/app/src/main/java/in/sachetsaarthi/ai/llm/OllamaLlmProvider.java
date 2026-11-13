package in.sachetsaarthi.ai.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.sachetsaarthi.ai.config.AiProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class OllamaLlmProvider implements LlmProvider {

    private static final Logger log = LoggerFactory.getLogger(OllamaLlmProvider.class);

    private final AiProperties props;
    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public OllamaLlmProvider(AiProperties props) {
        this.props = props;
        HttpClient client = null;
        try {
            client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();
        } catch (Throwable t) {
            log.warn("Could not initialize HttpClient for Ollama (running offline/sandboxed): {}", t.getMessage());
        }
        this.httpClient = client;
    }

    @Override
    public String id() {
        return "ollama";
    }

    @Override
    public LlmModelDescriptor descriptor() {
        return new LlmModelDescriptor("ollama", props.getLlm().getOllama().getModel(), "local");
    }

    @Override
    public boolean isAvailable() {
        if (httpClient == null) {
            return false;
        }
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(props.getLlm().getOllama().getBaseUrl() + "/api/tags"))
                    .timeout(Duration.ofSeconds(3))
                    .GET().build();
            HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            return res.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public LlmResponse generate(LlmRequest request) {
        String model = props.getLlm().getOllama().getModel();
        String provider = "ollama";
        if (!isAvailable()) {
            return LlmResponse.failure(provider, model, "Ollama provider unavailable");
        }
        try {
            String json = mapper.writeValueAsString(java.util.Map.of(
                    "model", model,
                    "system", request.systemPrompt(),
                    "prompt", request.userPrompt(),
                    "stream", false,
                    "options", java.util.Map.of(
                            "temperature", request.temperature(),
                            "num_predict", request.maxTokens()
                    )
            ));
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(props.getLlm().getOllama().getBaseUrl() + "/api/generate"))
                    .timeout(Duration.ofSeconds(props.getLlm().getTimeoutSeconds()))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();
            HttpResponse<String> res = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                return LlmResponse.failure(provider, model, "HTTP " + res.statusCode());
            }
            JsonNode node = mapper.readTree(res.body());
            String text = node.path("response").asText("");
            return new LlmResponse(true, text, provider, model, null, java.util.Map.of());
        } catch (Exception e) {
            log.warn("Ollama generation failed: {}", e.getMessage());
            return LlmResponse.failure(provider, model, "Generation failed: " + e.getMessage());
        }
    }
}