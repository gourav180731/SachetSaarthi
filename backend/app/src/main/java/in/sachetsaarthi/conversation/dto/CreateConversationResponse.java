package in.sachetsaarthi.conversation.dto;

import in.sachetsaarthi.conversation.domain.ConversationStatus;

import java.time.Instant;
import java.util.UUID;

public record CreateConversationResponse(
        UUID conversationId,
        String sessionToken,
        ConversationStatus status,
        String preferredLanguage,
        UUID linkedAlertId,
        Instant createdAt,
        Instant expiresAt
) {}
