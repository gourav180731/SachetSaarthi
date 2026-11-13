package in.sachetsaarthi.common.error;

/**
 * Thrown when an alert ingestion or parsing integration fails. Maps to HTTP 422.
 */
public class IntegrationException extends AppException {

    public IntegrationException(String message) {
        super("INTEGRATION_ERROR", message);
    }

    public IntegrationException(String message, Throwable cause) {
        super("INTEGRATION_ERROR", message, cause);
    }
}
