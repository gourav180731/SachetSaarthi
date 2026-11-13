package in.sachetsaarthi.knowledge.chunking;

import in.sachetsaarthi.knowledge.domain.KnowledgeChunk;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocument;
import in.sachetsaarthi.knowledge.domain.KnowledgeDocumentVersion;
import in.sachetsaarthi.knowledge.domain.KnowledgeExtraction;

import java.util.List;
import java.util.UUID;

/**
 * Abstraction for splitting extracted document text into chunks.
 */
public interface ChunkingStrategy {

    /**
     * Splits the extraction into ordered chunks.
     *
     * @param document   the owning document
     * @param version    the owning version
     * @param extraction the extraction result (must have non-blank normalized text)
     * @return ordered list of chunks (never null)
     */
    List<KnowledgeChunk> chunk(KnowledgeDocument document, KnowledgeDocumentVersion version,
                              KnowledgeExtraction extraction);
}
