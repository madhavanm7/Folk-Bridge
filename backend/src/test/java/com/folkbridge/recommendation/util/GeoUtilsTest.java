package com.folkbridge.recommendation.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link GeoUtils}. Pure logic — no Spring, no I/O.
 */
class GeoUtilsTest {

    private static final double TRICHY_LAT = 10.7905;
    private static final double TRICHY_LNG = 78.7047;
    private static final double THANJAVUR_LAT = 10.7850;
    private static final double THANJAVUR_LNG = 79.1378;
    private static final double MADURAI_LAT = 9.9252;
    private static final double MADURAI_LNG = 78.1198;

    @Test
    @DisplayName("same point distance is zero")
    void samePointIsZero() {
        double d = GeoUtils.haversineKm(TRICHY_LAT, TRICHY_LNG, TRICHY_LAT, TRICHY_LNG);
        assertThat(d).isEqualTo(0.0, org.assertj.core.api.Assertions.offset(0.001));
    }

    @Test
    @DisplayName("distance is symmetric")
    void symmetry() {
        double d1 = GeoUtils.haversineKm(TRICHY_LAT, TRICHY_LNG, THANJAVUR_LAT, THANJAVUR_LNG);
        double d2 = GeoUtils.haversineKm(THANJAVUR_LAT, THANJAVUR_LNG, TRICHY_LAT, TRICHY_LNG);
        assertThat(d1).isEqualTo(d2, org.assertj.core.api.Assertions.offset(0.001));
    }

    @Test
    @DisplayName("Trichy to Thanjavur is roughly 45-60 km")
    void trichyToThanjavur() {
        double d = GeoUtils.haversineKm(TRICHY_LAT, TRICHY_LNG, THANJAVUR_LAT, THANJAVUR_LNG);
        assertThat(d).isBetween(40.0, 60.0);
    }

    @Test
    @DisplayName("Trichy to Madurai is roughly 100-140 km")
    void trichyToMadurai() {
        double d = GeoUtils.haversineKm(TRICHY_LAT, TRICHY_LNG, MADURAI_LAT, MADURAI_LNG);
        assertThat(d).isBetween(100.0, 140.0);
    }

    @Test
    @DisplayName("distance increases with separation")
    void distanceIncreases() {
        double near = GeoUtils.haversineKm(TRICHY_LAT, TRICHY_LNG, TRICHY_LAT + 0.1, TRICHY_LNG);
        double far = GeoUtils.haversineKm(TRICHY_LAT, TRICHY_LNG, TRICHY_LAT + 1.0, TRICHY_LNG);
        assertThat(far).isGreaterThan(near);
        assertThat(near).isGreaterThan(0.0);
    }

    @Test
    @DisplayName("bounding box contains the centre and has expected latitude span")
    void boundingBoxContainsCentre() {
        double radiusKm = 50.0;
        GeoUtils.BoundingBox box = GeoUtils.boundingBox(TRICHY_LAT, TRICHY_LNG, radiusKm);
        assertThat(box.latMin()).isLessThanOrEqualTo(TRICHY_LAT);
        assertThat(box.latMax()).isGreaterThanOrEqualTo(TRICHY_LAT);
        assertThat(box.lonMin()).isLessThanOrEqualTo(TRICHY_LNG);
        assertThat(box.lonMax()).isGreaterThanOrEqualTo(TRICHY_LNG);
        // latitude span should be approx 2 * radius / 111.32
        assertThat(box.latMax() - box.latMin()).isEqualTo(2 * radiusKm / 111.32, org.assertj.core.api.Assertions.offset(0.001));
    }

    @Test
    @DisplayName("bounding box fully contains the circle of the given radius")
    void boundingBoxContainsCircle() {
        double radiusKm = 50.0;
        GeoUtils.BoundingBox box = GeoUtils.boundingBox(TRICHY_LAT, TRICHY_LNG, radiusKm);
        // The point straight north at the radius edge should still be inside the box (at latMax).
        double northEdge = GeoUtils.haversineKm(TRICHY_LAT, TRICHY_LNG, box.latMax(), TRICHY_LNG);
        assertThat(northEdge).isLessThanOrEqualTo(radiusKm + 1.0);
        // A point clearly outside the box is outside the radius.
        double far = GeoUtils.haversineKm(TRICHY_LAT, TRICHY_LNG, box.latMax() + 1.0, TRICHY_LNG);
        assertThat(far).isGreaterThan(radiusKm);
    }

    @Test
    @DisplayName("invalid latitude is rejected")
    void invalidLatitudeRejected() {
        assertThatThrownBy(() -> GeoUtils.haversineKm(100.0, 0.0, 0.0, 0.0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GeoUtils.haversineKm(-100.0, 0.0, 0.0, 0.0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GeoUtils.boundingBox(100.0, 0.0, 10.0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("invalid longitude is rejected")
    void invalidLongitudeRejected() {
        assertThatThrownBy(() -> GeoUtils.haversineKm(0.0, 200.0, 0.0, 0.0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GeoUtils.boundingBox(0.0, 200.0, 10.0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("non-positive radius is rejected")
    void nonPositiveRadiusRejected() {
        assertThatThrownBy(() -> GeoUtils.boundingBox(10.0, 10.0, 0.0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> GeoUtils.boundingBox(10.0, 10.0, -5.0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
