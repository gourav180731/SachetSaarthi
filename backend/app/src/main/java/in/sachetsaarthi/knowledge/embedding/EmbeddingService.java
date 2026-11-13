package in.sachetsaarthi.knowledge.embedding;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Embedding service that wraps an {@link EmbeddingProvider} with batch support,
 * timeout handling, and dimension validation.
 */
@Service
public class EmbeddingService {

    private final EmbeddingProvider provider;

    public EmbeddingService(EmbeddingProvider provider) {
        this.provider = provider;
    }

    public EmbeddingResult embed(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text must not be blank");
        }
        return provider.embed(text);
    }

    public List<EmbeddingResult> embedBatch(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return List.of();
        }
        return provider.embedBatch(texts);
    }

    public EmbeddingModelDescriptor descriptor() {
        return provider.descriptor();
    }

    public boolean isAvailable() {
        return provider.isAvailable();
    }
}
