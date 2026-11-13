package in.sachetsaarthi.ai.dto;

public record SourceResponse(
        String sourceId,
        String title,
        String versionId,
        Integer page,
        String section,
        String sourceType,
        String validityStatus
) {}