package in.sachetsaarthi.alerts.geo;

import in.sachetsaarthi.common.error.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeoJsonUtilTest {

    @Test
    void buildsClosedPolygonRing() {
        var points = List.of(
                List.of(85.0, 25.0),
                List.of(85.5, 25.0),
                List.of(85.5, 25.5)
        );
        String geojson = GeoJsonUtil.toPolygonGeoJson(points);
        assertThat(geojson).startsWith("{\"type\":\"Polygon\"");
        // Ring is closed: first point repeated at end.
        assertThat(geojson).endsWith("[85.0,25.0]]]}");
    }

    @Test
    void rejectsPolygonWithTooFewPoints() {
        assertThatThrownBy(() -> GeoJsonUtil.toPolygonGeoJson(List.of(List.of(85.0, 25.0))))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsInvalidLatitude() {
        assertThatThrownBy(() -> GeoJsonUtil.validateCoordinate(91.0, 85.0))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsInvalidLongitude() {
        assertThatThrownBy(() -> GeoJsonUtil.validateCoordinate(25.0, 181.0))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void buildsCircleGeoJson() {
        String geojson = GeoJsonUtil.toCircleGeoJson(25.25, 85.25, 10);
        assertThat(geojson).contains("\"lat\":25.25").contains("\"lon\":85.25").contains("\"radiusKm\":10.0");
    }

    @Test
    void rejectsNonPositiveCircleRadius() {
        assertThatThrownBy(() -> GeoJsonUtil.toCircleGeoJson(25.0, 85.0, 0))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void convertsCapCircleString() {
        String geojson = GeoJsonUtil.capCircleToGeoJson("25.25,85.25 10");
        assertThat(geojson).contains("\"lat\":25.25").contains("\"radiusKm\":10.0");
    }

    @Test
    void convertsCapPolygonString() {
        String geojson = GeoJsonUtil.capPolygonToGeoJson("25.0,85.0 25.5,85.0 25.5,85.5");
        assertThat(geojson).startsWith("{\"type\":\"Polygon\"");
    }

    @Test
    void rejectsMalformedCapCircle() {
        assertThatThrownBy(() -> GeoJsonUtil.capCircleToGeoJson("not-a-circle"))
                .isInstanceOf(ValidationException.class);
    }
}
