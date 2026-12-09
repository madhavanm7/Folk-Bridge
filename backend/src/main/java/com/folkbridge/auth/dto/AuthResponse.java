package com.folkbridge.auth.dto;

/**
 * Response returned after successful registration / login.
 */
public record AuthResponse(
        String token,
        String role,
        String email,
        Long id
) {
}
