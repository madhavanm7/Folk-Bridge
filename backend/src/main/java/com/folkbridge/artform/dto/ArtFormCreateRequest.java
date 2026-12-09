package com.folkbridge.artform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request to create or update an art form (ADMIN only). */
public record ArtFormCreateRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 1000) String description
) {
}
