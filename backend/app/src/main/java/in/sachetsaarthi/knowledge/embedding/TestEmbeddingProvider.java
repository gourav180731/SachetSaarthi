package in.sachetsaarthi.knowledge.embedding;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Deterministic test embedding provider.
 *
 * <p><strong>NOT FOR PRODUCTION.</strong> Generates pseudo-random but deterministic vectors
 * based on text hash. Used for unit and integration testing of the embedding pipeline.
 * Clearly distinguishable from real providers by its model name "test-deterministic".</p>
 */
@Component
@Profile({"test", "h2", "postgres", "dev"})
public class TestEmbeddingProvider implements EmbeddingProvider {

    private static final int DIMENSIONS = 8;
    private static final EmbeddingModelDescriptor DESCRIPTOR =
            new EmbeddingModelDescriptor("test", "test-deterministic", "1.0", DIMENSIONS);

    @Override
    public EmbeddingModelDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public EmbeddingResult embed(String text) {
        return new EmbeddingResult(toVector(text), DESCRIPTOR.model(), DESCRIPTOR.modelVersion(),
                DIMENSIONS, java.time.Instant.now());
    }

    @Override
    public List<EmbeddingResult> embedBatch(List<String> texts) {
        List<EmbeddingResult> results = new ArrayList<>();
        for (String t : texts) {
            results.add(embed(t));
        }
        return results;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    private List<Double> toVector(String text) {
        // Deterministic pseudo-random vector based on text hash.
        int hash = text.hashCode();
        List<Double> vec = new ArrayList<>(DIMENSIONS);
        for (int i = 0; i < DIMENSIONS; i++) {
            // Simple deterministic pseudo-random using the hash.
            double val = ((hash >> (i * 4)) & 0xF) / 15.0;
            vec.add(val);
        }
        // Normalize to unit length.
        double norm = 0;
        for (double v : vec) norm += v * v;
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (int i = 0; i < vec.size(); i++) vec.set(i, vec.get(i) / norm);
        }
        return vec;
    }
}
