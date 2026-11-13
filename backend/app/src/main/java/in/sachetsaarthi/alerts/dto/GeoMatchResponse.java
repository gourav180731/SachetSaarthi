package in.sachetsaarthi.alerts.dto;

import in.sachetsaarthi.alerts.geo.GeoMatchResult;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Response for geographic alert matching: the queried point and the active alerts whose
 * area contains it.
 */
public record GeoMatchResponse(
        double latitude,
        double longitude,
        boolean spatialEnabled,
        int matchCount,
        List<Match> matches
) {
    /** A single geographic match. */
    public record Match(
            UUID alertId,
            String event,
            String headline,
            String severity,
            String urgency,
            String status,
            Instant effective,
            Instant expires,
            String matchType
    ) {
        static Match from(GeoMatchResult r) {
            return new Match(
                    r.alertId(),
                    r.event(),
                    r.headline(),
                    r.severity().name(),
                    r.urgency().name(),
                    r.status().name(),
                    r.effective(),
                    r.expires(),
                    r.matchType().name()
            );
        }
    }

    public static GeoMatchResponse of(double latitude, double longitude, boolean spatialEnabled,
                                      List<GeoMatchResult> results) {
        List<Match> matches = results.stream().map(Match::from).toList();
        return new GeoMatchResponse(latitude, longitude, spatialEnabled, matches.size(), matches);
    }
}
