package in.sachetsaarthi.conversation.dto;

import in.sachetsaarthi.conversation.domain.MessageRole;

import java.time.Instant;
import java.util.UUID;

public record MessageHistoryResponse(
        UUID messageId,
        MessageRole role,
        String content,
        String language,
        String intent,
        String groundingStatus,
        int sequenceNumber,
        Instant createdAt
) {}
