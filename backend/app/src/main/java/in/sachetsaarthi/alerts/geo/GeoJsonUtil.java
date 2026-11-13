package in.sachetsaarthi.alerts.geo;

import in.sachetsaarthi.common.error.ValidationException;

import java.util.List;

/**
 * Geographic helpers for converting and validating alert areas.
 *
 * <p>Coordinates use WGS 84 (EPSG:4326): latitude [-90, 90], longitude [-180, 180].
 * See docs/location/GIS_AND_LOCATION.md.</p>
 */
public final class GeoJsonUtil {

    private GeoJsonUtil() {
    }

    /**
     * Builds a closed GeoJSON Polygon from a list of [lon, lat] pairs.
     * Ensures the ring is closed (first == last) as required by the GeoJSON spec.
     */
    public static String toPolygonGeoJson(List<List<Double>> points) {
        if (points == null || points.size() < 3) {
            throw new ValidationException("Polygon requires at least 3 coordinate pairs");
        }
        StringBuilder sb = new StringBuilder("{\"type\":\"Polygon\",\"coordinates\":[[");
        for (int i = 0; i < points.size(); i++) {
            List<Double> p = points.get(i);
            if (p == null || p.size() < 2) {
                throw new ValidationException("Each polygon point must be [longitude, latitude]");
            }
            double lon = p.get(0);
            double lat = p.get(1);
            validateCoordinate(lat, lon);
            if (i > 0) {
                sb.append(',');
            }
            sb.append('[').append(lon).append(',').append(lat).append(']');
        }
        // Close the ring
        List<Double> first = points.get(0);
        List<Double> last = points.get(points.size() - 1);
        if (!first.get(0).equals(last.get(0)) || !first.get(1).equals(last.get(1))) {
            sb.append(",[").append(first.get(0)).append(',').append(first.get(1)).append(']');
        }
        sb.append("]]}");
        return sb.toString();
    }

    /**
     * Builds a GeoJSON-ish circle representation: a centre point plus radius in km.
     */
    public static String toCircleGeoJson(double latitude, double longitude, double radiusKm) {
        validateCoordinate(latitude, longitude);
        if (radiusKm <= 0 || radiusKm > 1000) {
            throw new ValidationException("Circle radius must be between 0 and 1000 km");
        }
        return "{\"type\":\"Circle\",\"lat\":" + latitude + ",\"lon\":" + longitude
                + ",\"radiusKm\":" + radiusKm + "}";
    }

    /**
     * Parses a circle GeoJSON string of the form produced by {@link #toCircleGeoJson}
     * into {@code [latitude, longitude, radiusKm]}.
     *
     * @return the array, or {@code null} if the input is null/blank or not a circle
     */
    public static double[] parseCircleGeoJson(String circleGeoJson) {
        if (circleGeoJson == null || circleGeoJson.isBlank()) {
            return null;
        }
        try {
            com.fasterxml.jackson.databind.JsonNode node =
                    new com.fasterxml.jackson.databind.ObjectMapper().readTree(circleGeoJson);
            if (!"Circle".equals(node.path("type").asText())) {
                return null;
            }
            return new double[]{
                    node.path("lat").asDouble(),
                    node.path("lon").asDouble(),
                    node.path("radiusKm").asDouble()
            };
        } catch (Exception e) {
            return null;
        }
    }

    /** Validates a WGS 84 coordinate pair. */
    public static void validateCoordinate(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90) {
            throw new ValidationException("Latitude out of range [-90, 90]: " + latitude);
        }
        if (longitude < -180 || longitude > 180) {
            throw new ValidationException("Longitude out of range [-180, 180]: " + longitude);
        }
        if (Double.isNaN(latitude) || Double.isNaN(longitude)) {
            throw new ValidationException("Coordinate must be a valid number");
        }
    }

    /** Parses a CAP "circle" string: "lat,lon radius" (e.g., "23.0,85.0 10"). */
    public static String capCircleToGeoJson(String capCircle) {
        if (capCircle == null || capCircle.isBlank()) {
            return null;
        }
        String[] parts = capCircle.trim().split("\\s+");
        if (parts.length < 2) {
            throw new ValidationException("Invalid CAP circle format: " + capCircle);
        }
        String[] latLon = parts[0].split(",");
        if (latLon.length < 2) {
            throw new ValidationException("Invalid CAP circle centre: " + parts[0]);
        }
        double lat = Double.parseDouble(latLon[0]);
        double lon = Double.parseDouble(latLon[1]);
        double radiusKm = Double.parseDouble(parts[1]);
        return toCircleGeoJson(lat, lon, radiusKm);
    }

    /** Converts CAP polygon text ("lat,lon lat,lon ...") to GeoJSON Polygon. */
    public static String capPolygonToGeoJson(String capPolygon) {
        if (capPolygon == null || capPolygon.isBlank()) {
            return null;
        }
        String[] tokens = capPolygon.trim().split("\\s+");
        java.util.List<java.util.List<Double>> points = new java.util.ArrayList<>();
        for (String token : tokens) {
            String[] latLon = token.split(",");
            if (latLon.length < 2) {
                throw new ValidationException("Invalid CAP polygon point: " + token);
            }
            double lat = Double.parseDouble(latLon[0]);
            double lon = Double.parseDouble(latLon[1]);
            // GeoJSON expects [lon, lat]
            points.add(java.util.List.of(lon, lat));
        }
        return toPolygonGeoJson(points);
    }
}
