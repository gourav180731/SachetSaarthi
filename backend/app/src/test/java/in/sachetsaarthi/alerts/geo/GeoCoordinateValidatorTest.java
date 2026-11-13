package in.sachetsaarthi.alerts.geo;

import in.sachetsaarthi.common.error.ValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeoCoordinateValidatorTest {

    @Test
    void acceptsValidCoordinates() {
        assertThatCode(() -> new GeoPoint(25.25, 85.25)).doesNotThrowAnyException();
        assertThatCode(() -> new GeoPoint(-90.0, -180.0)).doesNotThrowAnyException();
        assertThatCode(() -> new GeoPoint(90.0, 180.0)).doesNotThrowAnyException();
    }

    @Test
    void rejectsLatitudeOutOfRange() {
        assertThatThrownBy(() -> new GeoPoint(91.0, 85.0)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new GeoPoint(-91.0, 85.0)).isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsLongitudeOutOfRange() {
        assertThatThrownBy(() -> new GeoPoint(25.0, 181.0)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new GeoPoint(25.0, -181.0)).isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsNonFiniteCoordinates() {
        assertThatThrownBy(() -> new GeoPoint(Double.NaN, 85.0)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> new GeoPoint(25.0, Double.POSITIVE_INFINITY)).isInstanceOf(ValidationException.class);
    }

    @Test
    void geojsonCircleRoundTrips() {
        String geojson = GeoJsonUtil.toCircleGeoJson(25.25, 85.25, 10);
        double[] parsed = GeoJsonUtil.parseCircleGeoJson(geojson);
        assertThat(parsed).isNotNull();
        assertThat(parsed[0]).isEqualTo(25.25);
        assertThat(parsed[1]).isEqualTo(85.25);
        assertThat(parsed[2]).isEqualTo(10.0);
    }

    @Test
    void parseCircleGeoJsonReturnsNullForInvalidInput() {
        assertThat(GeoJsonUtil.parseCircleGeoJson(null)).isNull();
        assertThat(GeoJsonUtil.parseCircleGeoJson("not json")).isNull();
        assertThat(GeoJsonUtil.parseCircleGeoJson("{\"type\":\"Polygon\"}")).isNull();
    }
}
