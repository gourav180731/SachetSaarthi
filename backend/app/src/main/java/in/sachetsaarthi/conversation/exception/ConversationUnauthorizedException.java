package in.sachetsaarthi.conversation.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class ConversationUnauthorizedException extends RuntimeException {
    public ConversationUnauthorizedException(String message) {
        super(message);
    }
}
