package in.sachetsaarthi.knowledge.retrieval;

import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.domain.KnowledgeChunk;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.knowledge.repository.KnowledgeChunkRepository;
import in.sachetsaarthi.knowledge.repository.KnowledgeDocumentRepository;
import in.sachetsaarthi.knowledge.vectorstore.VectorSearchResult;
import in.sachetsaarthi.knowledge.vectorstore.VectorStore;
import in.sachetsaarthi.knowledge.embedding.EmbeddingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Trusted knowledge retrieval service.
 *
 * <p>Retrieves knowledge chunks that belong to APPROVED, non-expired, non-withdrawn documents.
 * Approval and validity are enforced independently of vector ranking (docs/ai/KNOWLEDGE_MANAGEMENT.md).</p>
 *
 * <p>When pgvector is unavailable, semantic search degrades to token-aware keyword search over approved chunks.</p>
 */
@Service
public class KnowledgeRetrievalService {

    private static final Set<String> STOP_WORDS = Set.of(
            "what", "should", "could", "would", "you", "they", "this", "that", "with", "from",
            "have", "been", "were", "when", "where", "which", "about", "there", "their", "will",
            "your", "during", "the", "and", "for", "are", "but", "not", "any", "all", "our",
            "क्या", "करें", "चाहिए", "पर", "में", "से", "को", "का", "की", "के", "है", "हैं", "हूँ",
            "था", "थी", "थे", "हम", "आप", "तऽ", "रहल"
    );

    private final KnowledgeDocumentRepository documentRepository;
    private final KnowledgeChunkRepository chunkRepository;
    private final VectorStore vectorStore;
    private final EmbeddingService embeddingService;

    public KnowledgeRetrievalService(KnowledgeDocumentRepository documentRepository,
                                     KnowledgeChunkRepository chunkRepository,
                                     VectorStore vectorStore,
                                     EmbeddingService embeddingService) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.vectorStore = vectorStore;
        this.embeddingService = embeddingService;
    }

    /**
     * Retrieves knowledge chunks matching the query, filtered by approval and validity.
     *
     * @param query    search query (used for keyword matching; semantic if vector store available)
     * @param language optional language filter
     * @param category optional category/disaster type filter
     * @param topK     maximum number of results
     * @return list of retrieval results with provenance
     */
    @Transactional(readOnly = true)
    public List<KnowledgeRetrievalResult> search(String query, String language, String category, int topK) {
        // Step 1: Get all approved, valid documents.
        List<KnowledgeDocument> eligibleDocs = documentRepository.findEligibleForRetrieval(
                ApprovalStatus.APPROVED, Instant.now());

        // Filter by language and category.
        List<KnowledgeDocument> filtered = eligibleDocs.stream()
                .filter(d -> language == null || language.equalsIgnoreCase(d.getLanguage()))
                .filter(d -> category == null || category.equalsIgnoreCase(d.getDisasterType()))
                .toList();

        if (filtered.isEmpty()) {
            return List.of();
        }

        // Step 2: Get chunks for eligible documents.
        List<UUID> docIds = filtered.stream().map(KnowledgeDocument::getId).toList();
        Map<UUID, KnowledgeDocument> docMap = filtered.stream()
                .collect(Collectors.toMap(KnowledgeDocument::getId, d -> d));

        List<KnowledgeChunk> allChunks = new ArrayList<>();
        for (UUID docId : docIds) {
            allChunks.addAll(chunkRepository.findByDocumentId(docId));
        }

        // Step 3: Enhanced keyword search (exact substring + token matching).
        record ScoredChunk(KnowledgeChunk chunk, double score, String matchType) {}
        List<ScoredChunk> scoredChunks = new ArrayList<>();

        if (query == null || query.isBlank()) {
            for (KnowledgeChunk chunk : allChunks) {
                scoredChunks.add(new ScoredChunk(chunk, 1.0, "all"));
            }
        } else {
            String qLower = query.toLowerCase(Locale.ROOT);
            List<String> queryTokens = Arrays.stream(qLower.split("[\\s\\p{Punct}]+"))
                    .map(String::trim)
                    .filter(t -> t.length() > 2 && !STOP_WORDS.contains(t))
                    .toList();

            for (KnowledgeChunk chunk : allChunks) {
                String cText = chunk.getText().toLowerCase(Locale.ROOT);
                String cHeading = chunk.getSectionHeading() == null ? "" : chunk.getSectionHeading().toLowerCase(Locale.ROOT);

                // Priority 1: Exact substring match
                if (cText.contains(qLower) || cHeading.contains(qLower)) {
                    scoredChunks.add(new ScoredChunk(chunk, 1.0, "keyword-exact"));
                    continue;
                }

                // Priority 2: Token-based match
                if (!queryTokens.isEmpty()) {
                    long matches = queryTokens.stream()
                            .filter(t -> cText.contains(t) || cHeading.contains(t))
                            .count();
                    if (matches > 0) {
                        double tokenScore = 0.5 + 0.5 * ((double) matches / queryTokens.size());
                        scoredChunks.add(new ScoredChunk(chunk, tokenScore, "keyword-token"));
                    }
                }
            }
        }

        // Sort by score descending
        scoredChunks.sort((a, b) -> Double.compare(b.score(), a.score()));

        // Step 4: Build results with provenance.
        List<KnowledgeRetrievalResult> results = new ArrayList<>();
        for (ScoredChunk sc : scoredChunks) {
            KnowledgeChunk chunk = sc.chunk();
            KnowledgeDocument doc = docMap.get(chunk.getDocumentId());
            if (doc == null) continue;
            results.add(new KnowledgeRetrievalResult(
                    chunk.getId(),
                    chunk.getDocumentId(),
                    chunk.getVersionId(),
                    chunk.getText(),
                    chunk.getPageNumber(),
                    chunk.getSectionHeading(),
                    doc.getTitle(),
                    doc.getLanguage(),
                    doc.getDisasterType(),
                    sc.score(),
                    sc.matchType()
            ));
        }

        // Limit results.
        if (topK > 0 && results.size() > topK) {
            return results.subList(0, topK);
        }
        return results;
    }

    /**
     * Result of a knowledge retrieval operation, including provenance.
     */
    public record KnowledgeRetrievalResult(
            UUID chunkId,
            UUID documentId,
            UUID versionId,
            String text,
            Integer pageNumber,
            String sectionHeading,
            String documentTitle,
            String language,
            String disasterType,
            double score,
            String matchType
    ) {
    }
}
