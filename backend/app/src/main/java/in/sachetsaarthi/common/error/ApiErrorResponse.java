package in.sachetsaarthi.common.error;

import java.time.Instant;

/**
 * Standard API error response. Returned for all handled errors.
 * Never exposes internal details, stack traces, or secrets.
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String requestId
) {
}
