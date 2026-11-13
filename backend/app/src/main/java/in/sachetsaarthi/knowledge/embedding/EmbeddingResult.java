package in.sachetsaarthi.knowledge.embedding;

import java.time.Instant;
import java.util.List;

/**
 * Result of an embedding operation.
 */
public record EmbeddingResult(
        List<Double> vector,
        String model,
        String modelVersion,
        int dimensions,
        Instant createdAt
) {
}
