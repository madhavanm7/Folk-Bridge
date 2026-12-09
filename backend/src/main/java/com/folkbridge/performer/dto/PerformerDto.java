package com.folkbridge.performer.dto;

import java.math.BigDecimal;
import java.util.List;

/** Public performer profile (phone omitted unless caller is an ORGANIZER). */
public record PerformerDto(
        Long id,
        String displayName,
        String type,
        Integer groupSize,
        Integer experienceYears,
        String district,
        BigDecimal latitude,
        BigDecimal longitude,
        List<String> artForms,
        String bio,
        String profileImageUrl,
        boolean active,
        String phone
) {
}
