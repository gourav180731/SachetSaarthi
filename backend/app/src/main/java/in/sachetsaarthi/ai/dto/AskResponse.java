package in.sachetsaarthi.ai.dto;

import java.time.Instant;
import java.util.List;

public record AskResponse(
        String requestId,
        String status,
        String language,
        String intent,
        String answer,
        AlertContextResponse alertContext,
        List<SourceResponse> sources,
        List<String> limitations,
        String provider,
        String model,
        Instant generatedAt
) {}