package in.sachetsaarthi.conversation.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.util.UUID;

public record CreateConversationRequest(
        @JsonAlias({"initialLanguage", "language"}) String preferredLanguage,
        UUID alertId,
        String metadata
) {}
