package in.sachetsaarthi.alerts.geo;

/**
 * A validated WGS 84 coordinate. Latitude is [-90, 90], longitude is [-180, 180] (EPSG:4326).
 */
public record GeoPoint(double latitude, double longitude) {

    public GeoPoint {
        GeoCoordinateValidator.validate(latitude, longitude);
    }
}
