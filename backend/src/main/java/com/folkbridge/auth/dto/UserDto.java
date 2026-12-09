package com.folkbridge.auth.dto;

/**
 * Public representation of a user (never includes the password hash).
 */
public record UserDto(
        Long id,
        String email,
        String role
) {
}
