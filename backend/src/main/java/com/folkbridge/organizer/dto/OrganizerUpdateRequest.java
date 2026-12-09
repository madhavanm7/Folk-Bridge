package com.folkbridge.organizer.dto;

import jakarta.validation.constraints.NotBlank;

/** Request to create/update an organizer's own profile. */
public record OrganizerUpdateRequest(
        @NotBlank String organizationName,
        @NotBlank String district,
        String phone
) {
}
