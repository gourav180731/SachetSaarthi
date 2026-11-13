package in.sachetsaarthi.knowledge.vectorstore;

import java.util.UUID;

/**
 * A single result from a vector similarity search.
 */
public record VectorSearchResult(
        UUID chunkId,
        double score
) {
}
