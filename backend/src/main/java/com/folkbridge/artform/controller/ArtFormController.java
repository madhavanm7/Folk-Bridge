package com.folkbridge.artform.controller;

import com.folkbridge.artform.dto.ArtFormCreateRequest;
import com.folkbridge.artform.dto.ArtFormDto;
import com.folkbridge.artform.service.ArtFormService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Art form endpoints.
 * GET /art-forms — public. POST/PUT — ADMIN.
 */
@RestController
@RequestMapping("/api/art-forms")
@Tag(name = "Art Forms", description = "Traditional Tamil Nadu art forms")
public class ArtFormController {

    private final ArtFormService artFormService;

    public ArtFormController(ArtFormService artFormService) {
        this.artFormService = artFormService;
    }

    @Operation(summary = "List all art forms")
    @GetMapping
    public ResponseEntity<List<ArtFormDto>> getAll() {
        return ResponseEntity.ok(artFormService.getAll());
    }

    @Operation(summary = "Create an art form")
    @PostMapping
    public ResponseEntity<ArtFormDto> create(@Valid @RequestBody ArtFormCreateRequest request) {
        return ResponseEntity.ok(artFormService.create(request));
    }

    @Operation(summary = "Update an art form")
    @PutMapping("/{id}")
    public ResponseEntity<ArtFormDto> update(@PathVariable Long id,
                                             @Valid @RequestBody ArtFormCreateRequest request) {
        return ResponseEntity.ok(artFormService.update(id, request));
    }
}
