package in.sachetsaarthi.alerts.cap;

import java.util.List;

/**
 * Parsed representation of the core CAP 1.2 fields relevant to SachetSaarthi.
 * This is an intermediate structure between raw XML and the normalized Alert entity.
 *
 * <p>See docs/alerts/CAP_INTEGRATION.md for the field mapping table.</p>
 */
public record CapAlert(
        String identifier,
        String sender,
        String sent,
        String status,
        String msgType,
        String scope,
        String category,
        String event,
        String urgency,
        String severity,
        String certainty,
        String effective,
        String onset,
        String expires,
        String headline,
        String description,
        String instruction,
        String language,
        List<CapArea> areas,
        List<String> references
) {
    /** A single CAP {@code <area>} element. */
    public record CapArea(
            String areaDesc,
            List<String> polygons,
            List<String> circles
    ) {
    }
}
