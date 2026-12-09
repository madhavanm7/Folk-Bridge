package com.folkbridge.performer.dto;

import java.math.BigDecimal;
import java.util.List;

/** Performer's own profile (/me), includes phone and linked user. */
public record PerformerMeDto(
        Long id,
        Long userId,
        String email,
        String role,
        String displayName,
        String type,
        Integer groupSize,
        Integer experienceYears,
        String district,
        BigDecimal latitude,
        BigDecimal longitude,
        List<String> artForms,
        String bio,
        String phone,
        String profileImageUrl,
        boolean active
) {
}
