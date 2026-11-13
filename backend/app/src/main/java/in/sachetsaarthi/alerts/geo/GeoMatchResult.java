package in.sachetsaarthi.alerts.geo;

import in.sachetsaarthi.alerts.domain.AlertStatus;
import in.sachetsaarthi.alerts.domain.Severity;
import in.sachetsaarthi.alerts.domain.Urgency;

import java.time.Instant;
import java.util.UUID;

/**
 * Result of a geographic alert match: an active alert whose area contains the supplied point.
 *
 * @param alertId   alert identifier
 * @param event     hazard event (e.g. Flood)
 * @param headline  short alert headline
 * @param severity  CAP severity
 * @param urgency   CAP urgency
 * @param status    alert status
 * @param effective effective time
 * @param expires   expiry time
 * @param matchType which geometry matched (POLYGON or CIRCLE)
 * @param areaId    the matched area id
 */
public record GeoMatchResult(
        UUID alertId,
        String event,
        String headline,
        Severity severity,
        Urgency urgency,
        AlertStatus status,
        Instant effective,
        Instant expires,
        MatchType matchType,
        UUID areaId
) {
    /** Which geographic primitive produced the match. */
    public enum MatchType {
        POLYGON,
        CIRCLE
    }
}
