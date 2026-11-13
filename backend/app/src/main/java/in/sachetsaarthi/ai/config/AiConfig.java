package in.sachetsaarthi.ai.config;

import in.sachetsaarthi.ai.llm.LlmService;
import in.sachetsaarthi.ai.llm.OllamaLlmProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class AiConfig {

    @Bean
    public LlmService llmService(AiProperties props) {
        List<in.sachetsaarthi.ai.llm.LlmProvider> providers = new ArrayList<>();
        if (props.getLlm().isEnabled()) {
            providers.add(new OllamaLlmProvider(props));
        }
        return new LlmService(providers, props);
    }
}