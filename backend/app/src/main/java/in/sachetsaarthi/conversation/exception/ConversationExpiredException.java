package in.sachetsaarthi.conversation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.CONFLICT)
public class ConversationExpiredException extends RuntimeException {
    public ConversationExpiredException(UUID conversationId) {
        super("Conversation session has expired: " + conversationId);
    }
}
