package com.folkbridge.organizer.dto;

/** Organizer profile transferred to/from the API. */
public record OrganizerDto(
        Long id,
        String organizationName,
        String district,
        String phone
) {
}
