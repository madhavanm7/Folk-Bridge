package com.folkbridge.organizer.dto;

/** Organizer's own profile (/me), includes linked user. */
public record OrganizerMeDto(
        Long id,
        Long userId,
        String email,
        String role,
        String organizationName,
        String district,
        String phone
) {
}
