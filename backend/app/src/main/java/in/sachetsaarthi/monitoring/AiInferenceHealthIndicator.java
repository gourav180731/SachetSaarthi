package in.sachetsaarthi.monitoring;

import in.sachetsaarthi.ai.llm.LlmModelDescriptor;
import in.sachetsaarthi.ai.llm.LlmService;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom Actuator health indicator monitoring local AI inference provider status.
 */
@Component
public class AiInferenceHealthIndicator implements HealthIndicator {

    private final LlmService llmService;

    public AiInferenceHealthIndicator(LlmService llmService) {
        this.llmService = llmService;
    }

    @Override
    public Health health() {
        if (llmService == null) {
            return Health.down().withDetail("ai", "No LLM service configured").build();
        }
        boolean available = llmService.isAvailable();
        LlmModelDescriptor descriptor = llmService.descriptor();

        if (available) {
            return Health.up()
                    .withDetail("provider", descriptor.provider())
                    .withDetail("model", descriptor.model())
                    .build();
        }
        return Health.down()
                .withDetail("provider", descriptor.provider())
                .withDetail("model", descriptor.model())
                .withDetail("reason", "Local AI service is unreachable or initializing")
                .build();
    }
}
