package com.folkbridge.performer.controller;

import com.folkbridge.performer.dto.PerformerDto;
import com.folkbridge.performer.dto.PerformerMeDto;
import com.folkbridge.performer.dto.PerformerUpdateRequest;
import com.folkbridge.performer.service.PerformerService;
import com.folkbridge.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Performer profile endpoints.
 * GET/PUT /performers/me — own profile (PERFORMER, authenticated).
 * GET /performers/{id} — public (no phone unless caller is ORGANIZER).
 */
@RestController
@RequestMapping("/api/performers")
@Tag(name = "Performers", description = "Performer profiles")
public class PerformerController {

    private final PerformerService performerService;

    public PerformerController(PerformerService performerService) {
        this.performerService = performerService;
    }

    @Operation(summary = "Get own performer profile")
    @GetMapping("/me")
    @PreAuthorize("hasRole('PERFORMER')")
    public ResponseEntity<PerformerMeDto> getMe(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(performerService.getMe(currentUser));
    }

    @Operation(summary = "Update own performer profile")
    @PutMapping("/me")
    @PreAuthorize("hasRole('PERFORMER')")
    public ResponseEntity<PerformerMeDto> updateMe(@AuthenticationPrincipal UserPrincipal currentUser,
                                                   @Valid @RequestBody PerformerUpdateRequest request) {
        return ResponseEntity.ok(performerService.updateMe(currentUser, request));
    }

    @Operation(summary = "Get a public performer profile",
            description = "Phone number is only included when the caller is an ORGANIZER.")
    @GetMapping("/{id}")
    public ResponseEntity<PerformerDto> getPerformer(
            @Parameter(description = "Performer id") @PathVariable Long id) {
        boolean isOrganizer = false;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()
                && auth.getPrincipal() instanceof UserPrincipal principal) {
            isOrganizer = "ORGANIZER".equals(principal.getRole());
        }
        return ResponseEntity.ok(performerService.getPerformer(id, isOrganizer));
    }
}
