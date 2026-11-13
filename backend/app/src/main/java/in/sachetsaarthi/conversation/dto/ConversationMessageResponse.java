package in.sachetsaarthi.conversation.dto;

import in.sachetsaarthi.ai.dto.AlertContextResponse;
import in.sachetsaarthi.ai.dto.SourceResponse;
import in.sachetsaarthi.conversation.domain.ConversationStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Canonical conversation turn response DTO.
 * Fully supports online AI responses, offline verified answer cards, and degraded emergency fallbacks.
 */
public record ConversationMessageResponse(
        UUID conversationId,
        UUID messageId,
        int sequenceNumber,
        String answer,
        String language,
        String intent,
        String groundingStatus,
        AlertContextResponse alertContext,
        List<SourceResponse> sources,
        List<String> limitations,
        ConversationStatus conversationStatus,
        Instant createdAt,
        String mode,
        String confidence,
        boolean liveDataAvailable,
        String disclosure,
        List<String> steps,
        Map<String, Object> escalation,
        String knowledgeVersion,
        String reviewedAt
) {
    /**
     * Backward-compatible 12-argument constructor for existing tests and online callers.
     */
    public ConversationMessageResponse(
            UUID conversationId,
            UUID messageId,
            int sequenceNumber,
            String answer,
            String language,
            String intent,
            String groundingStatus,
            AlertContextResponse alertContext,
            List<SourceResponse> sources,
            List<String> limitations,
            ConversationStatus conversationStatus,
            Instant createdAt
    ) {
        this(
                conversationId,
                messageId,
                sequenceNumber,
                answer,
                language,
                intent,
                groundingStatus,
                alertContext,
                sources,
                limitations,
                conversationStatus,
                createdAt,
                "ONLINE",
                "HIGH",
                true,
                null,
                List.of(),
                Map.of(),
                "2026.11-rc1",
                "2026-11-06"
        );
    }
}
