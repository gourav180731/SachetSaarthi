package in.sachetsaarthi.alerts.geo;

import java.util.List;

/**
 * Geographic alert-matching service (Layer 3 GIS submodule).
 *
 * <p>Implementations determine which active alerts apply to a supplied location. Callers must
 * supply a real, authorised location — the system never invents a citizen's location
 * (docs/location/GIS_AND_LOCATION.md).</p>
 */
public interface GeoService {

    /**
     * Returns active alerts whose geographic area contains or covers the supplied point.
     *
     * <p>Only alerts that are ACTIVE at the query time, whose effective time has passed and
     * whose expiry time is in the future, are considered. CANCELLED, EXPIRED and DRAFT alerts
     * are excluded.</p>
     *
     * @param point the validated citizen location
     * @return matching alerts (possibly empty)
     */
    List<GeoMatchResult> findActiveAlertsContaining(GeoPoint point);

    /**
     * Returns whether the supplied point is inside the given alert's polygon or circle.
     * Used for testing and targeted checks.
     */
    boolean pointInAlertArea(java.util.UUID alertId, GeoPoint point);

    /**
     * Indicates whether this implementation performs real spatial queries
     * (PostGIS) or is a non-spatial fallback.
     */
    boolean isSpatialEnabled();
}
