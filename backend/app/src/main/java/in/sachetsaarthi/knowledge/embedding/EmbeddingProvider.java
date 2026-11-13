package in.sachetsaarthi.knowledge.embedding;

import java.util.List;

/**
 * Abstraction for an embedding model provider.
 *
 * <p>Implementations must be replaceable without changing callers (Rule 6 —
 * provider independence). See docs/ai/MODEL_PROVIDER_STRATEGY.md.</p>
 */
public interface EmbeddingProvider {

    /** Human-readable descriptor of the model. */
    EmbeddingModelDescriptor descriptor();

    /**
     * Generates an embedding for the given text.
     *
     * @param text input text
     * @return embedding result containing the vector and metadata
     */
    EmbeddingResult embed(String text);

    /**
     * Generates embeddings for a batch of texts.
     *
     * @param texts input texts
     * @return list of embedding results (same order as input)
     */
    List<EmbeddingResult> embedBatch(List<String> texts);

    /** Whether this provider is available and healthy. */
    boolean isAvailable();
}
