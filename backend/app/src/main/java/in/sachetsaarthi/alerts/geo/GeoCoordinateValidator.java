package in.sachetsaarthi.alerts.geo;

import in.sachetsaarthi.common.error.ValidationException;

/**
 * Centralised validation for WGS 84 coordinates.
 *
 * <p>Keeping this in one place avoids the common latitude/longitude order confusion:
 * we always take (latitude, longitude) in this API and convert to (lon, lat) only when
 * building PostGIS geometries or GeoJSON.</p>
 */
public final class GeoCoordinateValidator {

    private GeoCoordinateValidator() {
    }

    public static void validate(double latitude, double longitude) {
        if (Double.isNaN(latitude) || Double.isNaN(longitude)
                || Double.isInfinite(latitude) || Double.isInfinite(longitude)) {
            throw new ValidationException("Latitude and longitude must be finite numbers");
        }
        if (latitude < -90.0 || latitude > 90.0) {
            throw new ValidationException("Latitude out of range [-90, 90]: " + latitude);
        }
        if (longitude < -180.0 || longitude > 180.0) {
            throw new ValidationException("Longitude out of range [-180, 180]: " + longitude);
        }
    }
}
