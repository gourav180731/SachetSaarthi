package in.sachetsaarthi.knowledge.embedding;

/**
 * Descriptor for an embedding model.
 */
public record EmbeddingModelDescriptor(
        String provider,
        String model,
        String modelVersion,
        int vectorDimensions
) {
}
