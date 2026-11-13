package in.sachetsaarthi.common.error;

/**
 * Base type for expected, client-facing application exceptions.
 *
 * <p>These are translated to appropriate HTTP status codes by the
 * {@link GlobalExceptionHandler} and never expose internal details.</p>
 */
public abstract class AppException extends RuntimeException {

    private final String code;

    protected AppException(String code, String message) {
        super(message);
        this.code = code;
    }

    protected AppException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
