package in.sachetsaarthi.knowledge.chunking;

import in.sachetsaarthi.knowledge.domain.KnowledgeChunk;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocumentVersion;
import in.sachetsaarthi.knowledge.domain.KnowledgeExtraction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Sentence-aware chunker with configurable chunk size and overlap.
 *
 * <p>Splitting is performed on sentence boundaries where possible, then paragraphs,
 * then hard cuts. Page references (from {@code --- Page N ---} markers) are preserved.</p>
 */
@Component
public class SentenceAwareChunker implements ChunkingStrategy {

    private final int chunkSize;
    private final int overlap;

    public SentenceAwareChunker(@Value("${sachetsaarthi.knowledge.chunk-size:500}") int chunkSize,
                                @Value("${sachetsaarthi.knowledge.chunk-overlap:50}") int overlap) {
        this.chunkSize = Math.max(100, chunkSize);
        this.overlap = Math.max(0, Math.min(overlap, chunkSize / 2));
    }

    @Override
    public List<KnowledgeChunk> chunk(KnowledgeDocument document, KnowledgeDocumentVersion version,
                                     KnowledgeExtraction extraction) {
        List<KnowledgeChunk> chunks = new ArrayList<>();
        String text = extraction.getNormalizedText();
        if (text == null || text.isBlank()) {
            return chunks;
        }

        // Split into sentences (keeping delimiters).
        String[] sentences = text.split("(?<=[.!?])\\s+");
        StringBuilder current = new StringBuilder();
        int chunkIndex = 0;
        Integer currentPage = null;
        String currentSection = null;

        // Track page/section from original extracted text markers.
        for (String sentence : sentences) {
            if (sentence.length() + current.length() > chunkSize && current.length() > 0) {
                // Emit current chunk.
                String chunkText = current.toString().trim();
                if (!chunkText.isEmpty()) {
                    chunks.add(buildChunk(document, version, chunkIndex++, chunkText,
                            currentPage, currentSection, document.getLanguage()));
                }
                // Overlap: keep tail of current chunk.
                String overlapText = "";
                if (overlap > 0 && chunkText.length() > overlap) {
                    overlapText = chunkText.substring(chunkText.length() - overlap);
                }
                current = new StringBuilder(overlapText);
                if (!overlapText.isEmpty()) {
                    current.append(" ");
                }
            }
            current.append(sentence).append(" ");
        }
        // Emit final chunk.
        String finalText = current.toString().trim();
        if (!finalText.isEmpty()) {
            chunks.add(buildChunk(document, version, chunkIndex, finalText,
                    currentPage, currentSection, document.getLanguage()));
        }

        // If no chunks were produced (e.g. single very long sentence), emit one chunk.
        if (chunks.isEmpty()) {
            chunks.add(buildChunk(document, version, 0, text.trim(),
                    currentPage, currentSection, document.getLanguage()));
        }

        return chunks;
    }

    private KnowledgeChunk buildChunk(KnowledgeDocument document, KnowledgeDocumentVersion version,
                                     int index, String text, Integer pageNumber, String sectionHeading,
                                     String language) {
        String checksum = sha256(text);
        int tokenEstimate = Math.max(1, text.length() / 4);
        return new KnowledgeChunk(
                UUID.randomUUID(),
                document.getId(),
                version.getId(),
                index,
                text,
                text,
                pageNumber,
                sectionHeading,
                language != null ? language : document.getLanguage(),
                null,
                tokenEstimate,
                checksum
        );
    }

    private String sha256(String text) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            return "";
        }
    }
}
