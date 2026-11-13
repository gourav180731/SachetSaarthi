package in.sachetsaarthi.knowledge.dto;

import in.sachetsaarthi.knowledge.domain.KnowledgeChunk;

import java.util.UUID;

/**
 * Response for a knowledge chunk.
 */
public record KnowledgeChunkResponse(
        UUID id,
        UUID documentId,
        UUID versionId,
        int chunkIndex,
        String text,
        Integer pageNumber,
        String sectionHeading,
        String language,
        String category,
        Integer tokenEstimate
) {
    public static KnowledgeChunkResponse from(KnowledgeChunk chunk) {
        return new KnowledgeChunkResponse(
                chunk.getId(), chunk.getDocumentId(), chunk.getVersionId(), chunk.getChunkIndex(),
                chunk.getText(), chunk.getPageNumber(), chunk.getSectionHeading(),
                chunk.getLanguage(), chunk.getCategory(), chunk.getTokenEstimate());
    }
}
