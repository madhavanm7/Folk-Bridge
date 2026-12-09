package com.folkbridge.performer.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Set;

/** Request to create/update a performer's own profile. */
public record PerformerUpdateRequest(
        @NotBlank String displayName,
        @NotNull String type,
        @NotNull @Min(1) Integer groupSize,
        @NotNull @Min(0) Integer experienceYears,
        @NotBlank String district,
        @NotNull @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,
        @NotNull @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude,
        String bio,
        String phone,
        String profileImageUrl,
        Set<Long> artFormIds
) {
}
