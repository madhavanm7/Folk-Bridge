package com.folkbridge.festival.controller;

import com.folkbridge.festival.dto.FestivalDto;
import com.folkbridge.festival.dto.FestivalCreateRequest;
import com.folkbridge.festival.service.FestivalService;
import com.folkbridge.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Min;

/**
 * Festival endpoints.
 * POST — ORGANIZER. GET (list/detail) — public. PUT/DELETE — ORGANIZER owner.
 */
@RestController
@RequestMapping("/api/festivals")
@Tag(name = "Festivals", description = "Festivals organised by organisers")
public class FestivalController {

    private final FestivalService festivalService;

    public FestivalController(FestivalService festivalService) {
        this.festivalService = festivalService;
    }

    @Operation(summary = "Create a festival")
    @PostMapping
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<FestivalDto> create(@AuthenticationPrincipal UserPrincipal currentUser,
                                              @Valid @RequestBody FestivalCreateRequest request) {
        return ResponseEntity.ok(festivalService.create(currentUser, request));
    }

    @Operation(summary = "List festivals")
    @GetMapping
    public ResponseEntity<Page<FestivalDto>> getAll(
            @Parameter(description = "Page (0-based)") @Min(0) @RequestParam(required = false, defaultValue = "0") int page,
            @Parameter(description = "Page size") @Min(1) @RequestParam(required = false, defaultValue = "20") int size) {
        return ResponseEntity.ok(festivalService.getAll(page, size));
    }

    @Operation(summary = "Get a festival by id")
    @GetMapping("/{id}")
    public ResponseEntity<FestivalDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(festivalService.getById(id));
    }

    @Operation(summary = "Update a festival (owner only)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<FestivalDto> update(@PathVariable Long id,
                                              @AuthenticationPrincipal UserPrincipal currentUser,
                                              @Valid @RequestBody FestivalCreateRequest request) {
        return ResponseEntity.ok(festivalService.update(id, currentUser, request));
    }

    @Operation(summary = "Delete a festival (owner only)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal UserPrincipal currentUser) {
        festivalService.delete(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
