package in.sachetsaarthi.voice.dto;

import in.sachetsaarthi.ai.dto.SourceResponse;

import java.util.List;
import java.util.UUID;

/**
 * Response DTO for the end-to-end voice conversation turn.
 */
public record VoiceMessageResponse(
        UUID conversationId,
        String transcribedQuestion,
        String detectedLanguage,
        double transcriptionConfidence,
        String textResponse,
        String groundingStatus,
        String audioBase64,
        String audioMimeType,
        long audioDurationMs,
        List<SourceResponse> sources,
        List<String> limitations,
        int sequenceNumber
) {}
