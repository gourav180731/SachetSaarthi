package in.sachetsaarthi.ai.llm;

import in.sachetsaarthi.ai.config.AiProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class LlmService {

    private static final Logger log = LoggerFactory.getLogger(LlmService.class);

    private final List<LlmProvider> providers;
    private final AiProperties props;

    public LlmService(List<LlmProvider> providers, AiProperties props) {
        this.providers = providers;
        this.props = props;
    }

    public LlmProvider selectProvider() {
        String configured = props.getLlm().getProvider();
        for (LlmProvider p : providers) {
            if (p.id().equalsIgnoreCase(configured)) return p;
        }
        if (!providers.isEmpty()) return providers.get(0);
        return null;
    }

    public boolean isAvailable() {
        LlmProvider p = selectProvider();
        return p != null && p.isAvailable();
    }

    public LlmModelDescriptor descriptor() {
        LlmProvider p = selectProvider();
        if (p == null) return new LlmModelDescriptor("none", "none", "none");
        return p.descriptor();
    }

    public LlmResponse generate(LlmRequest request) {
        LlmProvider p = selectProvider();
        if (p == null) {
            return LlmResponse.failure("none", "none", "No LLM provider configured");
        }
        if (!p.isAvailable()) {
            return LlmResponse.failure(p.id(), p.descriptor().model(), "Provider unavailable");
        }
        try {
            return p.generate(request);
        } catch (Exception e) {
            log.warn("LLM generation error: {}", e.getMessage());
            return LlmResponse.failure(p.id(), p.descriptor().model(), "Generation error: " + e.getMessage());
        }
    }
}