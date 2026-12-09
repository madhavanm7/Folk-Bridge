package com.folkbridge.recommendation.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Recommendation item returned by GET /recommendations/festivals.
 * Sorted by start_date then distance.
 */
public record FestivalRecommendationItem(
        Long festivalId,
        String name,
        String district,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalDate startDate,
        LocalDate endDate,
        List<String> artForms,
        Double distanceKm
) {
}
