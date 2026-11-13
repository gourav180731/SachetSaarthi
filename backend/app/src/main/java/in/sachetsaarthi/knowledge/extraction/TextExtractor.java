package in.sachetsaarthi.knowledge.extraction;

import in.sachetsaarthi.knowledge.domain.KnowledgeExtraction;

/**
 * Abstraction for text extraction from a stored document.
 *
 * <p>Implementations must treat the document as untrusted data and must not execute
 * embedded content (macros, scripts). See docs/ai/KNOWLEDGE_MANAGEMENT.md.</p>
 */
public interface TextExtractor {

    /**
     * Extracts text from the given bytes.
     *
     * @param bytes       raw document bytes
     * @param filename    original filename (for format detection)
     * @param contentType MIME type
     * @return extraction result (never null; may have status FAILED)
     */
    KnowledgeExtraction extract(byte[] bytes, String filename, String contentType);
}
