package in.sachetsaarthi.ai.llm;

import in.sachetsaarthi.ai.config.AiProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LlmServiceTest {

    private AiProperties props;

    @BeforeEach
    void setUp() {
        props = new AiProperties();
    }

    @Test
    void selectsConfiguredProvider() {
        props.getLlm().setProvider("test");
        TestLlmProvider testProvider = new TestLlmProvider("Test response", true);
        LlmService service = new LlmService(List.of(testProvider), props);

        assertThat(service.selectProvider()).isSameAs(testProvider);
        assertThat(service.isAvailable()).isTrue();
        assertThat(service.descriptor().provider()).isEqualTo("test");
    }

    @Test
    void returnsUnavailableWhenNoProvider() {
        LlmService service = new LlmService(List.of(), props);

        assertThat(service.selectProvider()).isNull();
        assertThat(service.isAvailable()).isFalse();
        assertThat(service.descriptor().provider()).isEqualTo("none");

        LlmResponse resp = service.generate(new LlmRequest("system", "user", 0.2, 100));
        assertThat(resp.success()).isFalse();
        assertThat(resp.error()).contains("No LLM provider configured");
    }

    @Test
    void returnsFailureWhenProviderUnavailable() {
        props.getLlm().setProvider("test");
        TestLlmProvider testProvider = new TestLlmProvider("Test response", false);
        LlmService service = new LlmService(List.of(testProvider), props);

        assertThat(service.isAvailable()).isFalse();
        LlmResponse resp = service.generate(new LlmRequest("system", "user", 0.2, 100));
        assertThat(resp.success()).isFalse();
        assertThat(resp.error()).contains("Provider unavailable");
    }

    @Test
    void generatesSuccessfullyWhenProviderAvailable() {
        props.getLlm().setProvider("test");
        TestLlmProvider testProvider = new TestLlmProvider("Expected response", true);
        LlmService service = new LlmService(List.of(testProvider), props);

        LlmResponse resp = service.generate(new LlmRequest("system", "user", 0.2, 100));
        assertThat(resp.success()).isTrue();
        assertThat(resp.text()).isEqualTo("Expected response");
        assertThat(resp.provider()).isEqualTo("test");
    }
}
