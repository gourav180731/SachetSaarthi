package in.sachetsaarthi.knowledge.vectorstore;

import in.sachetsaarthi.knowledge.embedding.EmbeddingModelDescriptor;

import java.util.List;
import java.util.UUID;

/**
 * Abstraction over a vector store.
 *
 * <p>Implementations persist and query embeddings. The abstraction allows replacing
 * an in-memory store (tests) with a pgvector-backed store (production) when pgvector
 * is available, without changing callers.</p>
 *
 * <p>IMPORTANT: This interface is the seam for pgvector. Until pgvector is installed,
 * only {@link InMemoryVectorStore} is available and is clearly marked as NOT for production.</p>
 */
public interface VectorStore {

    /**
     * Stores an embedding for a knowledge chunk.
     *
     * @param chunkId       the knowledge chunk id
     * @param documentId    the owning document id
     * @param versionId     the owning version id
     * @param vector        the embedding vector
     * @param model         model descriptor
     * @param language      chunk language
     * @param category      chunk category (nullable)
     */
    void store(UUID chunkId, UUID documentId, UUID versionId, float[] vector,
               EmbeddingModelDescriptor model, String language, String category);

    /**
     * Searches for similar embeddings using cosine distance.
     *
     * @param queryVector   the query embedding
     * @param topK          maximum number of results
     * @param model         the model whose vectors should be searched (dimension check)
     * @param languageFilter optional language filter (null = no filter)
     * @param categoryFilter optional category filter (null = no filter)
     * @return ranked list of (chunkId, score) pairs, highest score first
     */
    List<VectorSearchResult> search(float[] queryVector, int topK, EmbeddingModelDescriptor model,
                                    String languageFilter, String categoryFilter);

    /**
     * Deletes all embeddings for a document (e.g. on withdrawal).
     *
     * @param documentId the document id
     */
    void deleteByDocument(UUID documentId);

    /**
     * Deletes all embeddings for a version.
     *
     * @param versionId the version id
     */
    void deleteByVersion(UUID versionId);

    /**
     * Whether this store is backed by a persistent database (pgvector) or is in-memory.
     */
    boolean isPersistent();
}
