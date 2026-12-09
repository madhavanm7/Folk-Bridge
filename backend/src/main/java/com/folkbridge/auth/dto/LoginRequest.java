package com.folkbridge.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request to log in.
 */
public record LoginRequest(
        @Email @NotBlank String email,
        @NotBlank String password
) {
}
