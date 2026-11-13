package in.sachetsaarthi.alerts.dto;

import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Request body for updating an existing alert (docs/backend/API_DESIGN.md).
 * Identifier and sender are immutable; geographic areas are not changed by this operation.
 */
public record UpdateAlertRequest(
        @NotBlank @Size(max = 512) String headline,
        @NotBlank String description,
        String instruction,
        @NotNull Severity severity,
        @NotNull Urgency urgency,
        @NotNull Certainty certainty,
        @NotNull Instant effectiveTime,
        Instant onsetTime,
        @NotNull Instant expiryTime
) {
}
