package com.folkbridge.recommendation.util;

/**
 * Pure geo helpers: Haversine great-circle distance and bounding-box prefilter.
 * No Spring, no I/O — trivially unit-testable.
 *
 * <p>Notes (decisions):
 * <ul>
 *   <li>1&deg; latitude &#8776; 111.32 km (constant per spec).</li>
 *   <li>Longitude degrees are scaled by {@code cos(latitude)}.</li>
 *   <li>All FolkBridge data is inside India (~68&ndash;97&deg; E), so the
 *       antimeridian (&plusmn;180&deg;) is never crossed and no longitude wrapping is applied.</li>
 * </ul>
 */
public final class GeoUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double KM_PER_DEGREE_LAT = 111.32;

    private GeoUtils() {
    }

    /**
     * Great-circle distance between two points using the Haversine formula.
     *
     * @throws IllegalArgumentException if any coordinate is out of range
     */
    public static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        validateLat(lat1);
        validateLon(lon1);
        validateLat(lat2);
        validateLon(lon2);

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);
        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Bounding box that fully contains the circle of {@code radiusKm} around {@code (lat, lng)}.
     * Used as a SQL prefilter before the exact Haversine check.
     *
     * @throws IllegalArgumentException if coordinates are out of range or radius is not positive
     */
    public static BoundingBox boundingBox(double lat, double lng, double radiusKm) {
        validateLat(lat);
        validateLon(lng);
        if (radiusKm <= 0) {
            throw new IllegalArgumentException("radiusKm must be positive, was " + radiusKm);
        }

        double latDelta = radiusKm / KM_PER_DEGREE_LAT;
        double latMin = lat - latDelta;
        double latMax = lat + latDelta;

        double lonDelta = radiusKm / (KM_PER_DEGREE_LAT * Math.cos(Math.toRadians(lat)));
        double lonMin = lng - lonDelta;
        double lonMax = lng + lonDelta;

        return new BoundingBox(latMin, latMax, lonMin, lonMax);
    }

    public record BoundingBox(double latMin, double latMax, double lonMin, double lonMax) {
    }

    private static void validateLat(double lat) {
        if (lat < -90.0 || lat > 90.0 || Double.isNaN(lat) || Double.isInfinite(lat)) {
            throw new IllegalArgumentException("Latitude must be in [-90, 90], was " + lat);
        }
    }

    private static void validateLon(double lon) {
        if (lon < -180.0 || lon > 180.0 || Double.isNaN(lon) || Double.isInfinite(lon)) {
            throw new IllegalArgumentException("Longitude must be in [-180, 180], was " + lon);
        }
    }
}
