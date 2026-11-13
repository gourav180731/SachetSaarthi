package in.sachetsaarthi.voice.dto;

/**
 * Response DTO for speech transcription API.
 */
public record TranscriptionResponse(
        String text,
        String language,
        double confidence,
        long latencyMs,
        boolean lowConfidence,
        String provider
) {}
