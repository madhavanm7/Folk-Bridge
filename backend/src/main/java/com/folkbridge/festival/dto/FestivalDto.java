package com.folkbridge.festival.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Festival transferred to/from the API. */
public record FestivalDto(
        Long id,
        Long organizerId,
        String organizerName,
        String name,
        String description,
        String district,
        BigDecimal latitude,
        BigDecimal longitude,
        LocalDate startDate,
        LocalDate endDate,
        List<String> artForms
) {
}
