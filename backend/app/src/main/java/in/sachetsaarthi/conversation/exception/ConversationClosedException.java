package in.sachetsaarthi.conversation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.CONFLICT)
public class ConversationClosedException extends RuntimeException {
    public ConversationClosedException(UUID conversationId) {
        super("Conversation session is closed: " + conversationId);
    }
}
