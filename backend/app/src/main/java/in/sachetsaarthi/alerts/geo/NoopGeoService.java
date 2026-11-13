package in.sachetsaarthi.alerts.geo;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * No-op geographic service for environments without PostGIS (e.g. the H2 {@code test} profile).
 *
 * <p>It performs NO spatial matching and reports {@link #isSpatialEnabled()} as {@code false},
 * so callers and tests can distinguish "no match" from "spatial disabled". This prevents H2
 * from being mistaken for real PostGIS verification.</p>
 */
@Service
@Profile({"test", "h2"})
public class NoopGeoService implements GeoService {

    @Override
    public List<GeoMatchResult> findActiveAlertsContaining(GeoPoint point) {
        return List.of();
    }

    @Override
    public boolean pointInAlertArea(UUID alertId, GeoPoint point) {
        return false;
    }

    @Override
    public boolean isSpatialEnabled() {
        return false;
    }
}
