package in.sachetsaarthi.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

/**
 * Request to upload a knowledge document.
 */
public record DocumentUploadRequest(
        @NotBlank String title,
        String description,
        @NotBlank String language,
        String disasterType,
        UUID categoryId,
        UUID sourceId,
        Instant publicationDate,
        Instant effectiveDate,
        Instant reviewDate,
        Instant expiryDate
) {
}
