package in.sachetsaarthi.conversation.dto;

import in.sachetsaarthi.conversation.domain.ConversationStatus;

import java.time.Instant;
import java.util.UUID;

public record ConversationDetailsResponse(
        UUID conversationId,
        ConversationStatus status,
        String preferredLanguage,
        UUID linkedAlertId,
        int messageCount,
        Instant createdAt,
        Instant lastActivityAt,
        Instant expiresAt,
        String metadata
) {}
