package in.sachetsaarthi.alerts.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Request body for geographic alert matching. The location must be supplied by an
 * authorised caller — the system never invents a citizen's location.
 */
public record GeoMatchRequest(
        @NotNull Double latitude,
        @NotNull Double longitude
) {
}
