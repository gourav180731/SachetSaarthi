package in.sachetsaarthi.ai.llm;

import in.sachetsaarthi.ai.config.AiProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OllamaLlmProviderTest {

    private AiProperties props;

    @BeforeEach
    void setUp() {
        props = new AiProperties();
    }

    @Test
    void descriptorReturnsConfiguredValues() {
        props.getLlm().getOllama().setModel("qwen2.5:3b");
        OllamaLlmProvider provider = new OllamaLlmProvider(props);

        assertThat(provider.id()).isEqualTo("ollama");
        assertThat(provider.descriptor().provider()).isEqualTo("ollama");
        assertThat(provider.descriptor().model()).isEqualTo("qwen2.5:3b");
        assertThat(provider.descriptor().version()).isEqualTo("local");
    }

    @Test
    void unreachableUrlReturnsUnavailableWithoutThrowing() {
        props.getLlm().getOllama().setBaseUrl("http://localhost:59999");
        OllamaLlmProvider provider = new OllamaLlmProvider(props);

        assertThat(provider.isAvailable()).isFalse();

        LlmResponse response = provider.generate(new LlmRequest("system", "hello", 0.2, 50));
        assertThat(response.success()).isFalse();
        assertThat(response.error()).contains("unavailable");
    }

    @Test
    void liveGenerationIfOllamaIsRunning() {
        // Points to standard local Ollama port
        props.getLlm().getOllama().setBaseUrl("http://localhost:11434");
        props.getLlm().getOllama().setModel("qwen2.5:3b");
        OllamaLlmProvider provider = new OllamaLlmProvider(props);

        if (provider.isAvailable()) {
            LlmResponse response = provider.generate(new LlmRequest(
                    "You are a test assistant. Answer in one word.",
                    "Say 'READY'",
                    0.1,
                    20
            ));
            assertThat(response.success()).isTrue();
            assertThat(response.text()).isNotBlank();
            assertThat(response.provider()).isEqualTo("ollama");
            assertThat(response.model()).isEqualTo("qwen2.5:3b");
        }
    }
}
