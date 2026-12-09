package com.folkbridge.recommendation.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Recommendation item returned by GET /recommendations/performers.
 * Matches the spec: performerId, displayName, type, groupSize, experienceYears,
 * district, latitude, longitude, artForms[], distanceKm (1 decimal), matchPercent.
 */
public record PerformerRecommendationItem(
        Long performerId,
        String displayName,
        String type,
        Integer groupSize,
        Integer experienceYears,
        String district,
        BigDecimal latitude,
        BigDecimal longitude,
        List<String> artForms,
        Double distanceKm,
        Integer matchPercent
) {
}
