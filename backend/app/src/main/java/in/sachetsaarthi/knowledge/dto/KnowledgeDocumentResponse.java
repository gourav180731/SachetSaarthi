package in.sachetsaarthi.knowledge.dto;

import in.sachetsaarthi.knowledge.domain.ApprovalStatus;
import in.sachetsaarthi.knowledge.domain.ProcessingStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * Response for a knowledge document.
 */
public record KnowledgeDocumentResponse(
        UUID id,
        String title,
        String description,
        String originalFilename,
        String contentType,
        long fileSize,
        String checksumSha256,
        UUID sourceId,
        UUID categoryId,
        String disasterType,
        String language,
        Instant publicationDate,
        Instant effectiveDate,
        Instant reviewDate,
        Instant expiryDate,
        ProcessingStatus processingStatus,
        ApprovalStatus approvalStatus,
        Integer currentVersion,
        Instant uploadedAt,
        Instant updatedAt
) {
}
