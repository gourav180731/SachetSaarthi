package in.sachetsaarthi.ai.llm;

import in.sachetsaarthi.ai.config.AiProperties;

import java.util.Map;

/**
 * Test-only deterministic LLM provider. Must never be used as production default.
 */
public class TestLlmProvider implements LlmProvider {

    private final String response;
    private final boolean available;

    public TestLlmProvider(String response) {
        this(response, true);
    }

    public TestLlmProvider(String response, boolean available) {
        this.response = response;
        this.available = available;
    }

    @Override
    public String id() { return "test"; }

    @Override
    public LlmResponse generate(LlmRequest request) {
        if (!available) return LlmResponse.failure("test", "test-model", "unavailable");
        return new LlmResponse(true, response, "test", "test-model", null, Map.of());
    }

    @Override
    public boolean isAvailable() { return available; }

    @Override
    public LlmModelDescriptor descriptor() {
        return new LlmModelDescriptor("test", "test-model", "test");
    }
}