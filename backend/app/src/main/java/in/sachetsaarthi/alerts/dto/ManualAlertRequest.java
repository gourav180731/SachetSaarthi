package in.sachetsaarthi.alerts.dto;

import in.sachetsaarthi.alerts.domain.Certainty;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

/**
 * Request body for creating a manual (development) alert.
 * See docs/alerts/MANUAL_ALERT_SYSTEM.md.
 */
public record ManualAlertRequest(
        @NotBlank @Size(max = 255) String identifier,
        @NotBlank @Size(max = 255) String sender,
        @NotBlank @Size(max = 255) String event,
        @Size(max = 64) String category,
        @Size(max = 32) String scope,
        @NotNull Urgency urgency,
        @NotNull Severity severity,
        @NotNull Certainty certainty,
        @NotNull Instant effectiveTime,
        Instant onsetTime,
        @NotNull Instant expiryTime,
        @NotBlank @Size(max = 512) String headline,
        @NotBlank String description,
        String instruction,
        @NotBlank @Size(max = 16) String language,
        List<@Valid AreaRequest> areas
) {
    /** Geographic area for a manual alert. */
    public record AreaRequest(
            @Size(max = 1024) String areaDescription,
            List<List<Double>> polygon,
            CircleRequest circle
    ) {
    }

    /** Circle area: centre point and radius in kilometres. */
    public record CircleRequest(
            @NotNull Double latitude,
            @NotNull Double longitude,
            @NotNull Double radiusKm
    ) {
    }
}
