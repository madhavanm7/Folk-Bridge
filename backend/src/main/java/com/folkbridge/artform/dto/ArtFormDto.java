package com.folkbridge.artform.dto;

/** Art form transferred to/from the API. */
public record ArtFormDto(
        Long id,
        String name,
        String description
) {
}
