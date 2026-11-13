package in.sachetsaarthi.common.error;

/**
 * Thrown when input fails business validation. Maps to HTTP 400.
 */
public class ValidationException extends AppException {

    public ValidationException(String message) {
        super("VALIDATION_ERROR", message);
    }

    public ValidationException(String message, Throwable cause) {
        super("VALIDATION_ERROR", message, cause);
    }
}
