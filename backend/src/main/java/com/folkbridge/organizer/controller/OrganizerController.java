package com.folkbridge.organizer.controller;

import com.folkbridge.organizer.dto.OrganizerMeDto;
import com.folkbridge.organizer.dto.OrganizerUpdateRequest;
import com.folkbridge.organizer.service.OrganizerService;
import com.folkbridge.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Organizer profile endpoints.
 * GET/PUT /organizers/me — own profile (ORGANIZER).
 */
@RestController
@RequestMapping("/api/organizers")
@Tag(name = "Organizers", description = "Organizer profiles")
public class OrganizerController {

    private final OrganizerService organizerService;

    public OrganizerController(OrganizerService organizerService) {
        this.organizerService = organizerService;
    }

    @Operation(summary = "Get own organizer profile")
    @GetMapping("/me")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<OrganizerMeDto> getMe(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(organizerService.getMe(currentUser));
    }

    @Operation(summary = "Update own organizer profile")
    @PutMapping("/me")
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<OrganizerMeDto> updateMe(@AuthenticationPrincipal UserPrincipal currentUser,
                                                   @Valid @RequestBody OrganizerUpdateRequest request) {
        return ResponseEntity.ok(organizerService.updateMe(currentUser, request));
    }
}
