package in.sachetsaarthi.knowledge.vectorstore;

import in.sachetsaarthi.knowledge.embedding.EmbeddingModelDescriptor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory vector store for testing and development.
 *
 * <p><strong>NOT FOR PRODUCTION.</strong> Vectors are lost on restart. This exists so that
 * the embedding pipeline and retrieval flow can be exercised without pgvector. When pgvector
 * is installed, replace with a PgVectorVectorStore implementation.</p>
 */
@Component
@Profile({"test", "h2", "postgres", "dev"})
public class InMemoryVectorStore implements VectorStore {

    private final Map<UUID, StoredVector> vectors = new ConcurrentHashMap<>();

    private record StoredVector(UUID chunkId, UUID documentId, UUID versionId, float[] vector,
                                EmbeddingModelDescriptor model, String language, String category) {
    }

    @Override
    public void store(UUID chunkId, UUID documentId, UUID versionId, float[] vector,
                      EmbeddingModelDescriptor model, String language, String category) {
        if (vector == null || vector.length == 0) {
            throw new IllegalArgumentException("Vector must not be empty");
        }
        if (vector.length != model.vectorDimensions()) {
            throw new IllegalArgumentException("Vector dimension " + vector.length
                    + " does not match model dimension " + model.vectorDimensions());
        }
        vectors.put(chunkId, new StoredVector(chunkId, documentId, versionId, vector.clone(), model, language, category));
    }

    @Override
    public List<VectorSearchResult> search(float[] queryVector, int topK, EmbeddingModelDescriptor model,
                                          String languageFilter, String categoryFilter) {
        if (queryVector == null || queryVector.length != model.vectorDimensions()) {
            throw new IllegalArgumentException("Query vector dimension mismatch");
        }
        List<VectorSearchResult> results = new ArrayList<>();
        for (StoredVector sv : vectors.values()) {
            if (!sv.model().model().equals(model.model())) {
                continue; // skip incompatible models
            }
            if (languageFilter != null && !languageFilter.equals(sv.language())) {
                continue;
            }
            if (categoryFilter != null && !categoryFilter.equals(sv.category())) {
                continue;
            }
            double score = cosineSimilarity(queryVector, sv.vector());
            results.add(new VectorSearchResult(sv.chunkId(), score));
        }
        results.sort(Comparator.comparingDouble(VectorSearchResult::score).reversed());
        if (topK > 0 && results.size() > topK) {
            return results.subList(0, topK);
        }
        return results;
    }

    @Override
    public void deleteByDocument(UUID documentId) {
        vectors.entrySet().removeIf(e -> e.getValue().documentId().equals(documentId));
    }

    @Override
    public void deleteByVersion(UUID versionId) {
        vectors.entrySet().removeIf(e -> e.getValue().versionId().equals(versionId));
    }

    @Override
    public boolean isPersistent() {
        return false;
    }

    private double cosineSimilarity(float[] a, float[] b) {
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        double denom = Math.sqrt(normA) * Math.sqrt(normB);
        return denom == 0 ? 0.0 : dot / denom;
    }
}
