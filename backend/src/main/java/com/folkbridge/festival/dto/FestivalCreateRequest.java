package com.folkbridge.festival.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/** Request to create or update a festival (ORGANIZER only). */
public record FestivalCreateRequest(
        @NotBlank String name,
        String description,
        @NotBlank String district,
        @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,
        @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        Set<Long> artFormIds
) {
}
