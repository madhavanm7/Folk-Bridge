package com.folkbridge.recommendation.controller;

import com.folkbridge.recommendation.dto.FestivalRecommendationItem;
import com.folkbridge.recommendation.dto.PerformerRecommendationItem;
import com.folkbridge.recommendation.service.RecommendationService;
import com.folkbridge.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Recommendation endpoints.
 * GET /recommendations/performers — performers by art form + distance (ORGANIZER).
 * GET /recommendations/festivals — upcoming festivals by performer's art forms + location (PERFORMER).
 */
@RestController
@RequestMapping("/api/recommendations")
@Validated
@Tag(name = "Recommendations", description = "Location- and category-based recommendation")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @Operation(summary = "Find performers by art form and distance")
    @GetMapping("/performers")
    public Page<PerformerRecommendationItem> findPerformers(
            @Parameter(description = "Required art form id") @NotNull @RequestParam Long artFormId,
            @Parameter(description = "Required latitude") @NotNull
            @DecimalMin("-90") @DecimalMax("90") @RequestParam Double lat,
            @Parameter(description = "Required longitude") @NotNull
            @DecimalMin("-180") @DecimalMax("180") @RequestParam Double lng,
            @Parameter(description = "Search radius in km (default 50, max 300)")
            @DecimalMin("0.1") @DecimalMax("300") @RequestParam(required = false) Double radiusKm,
            @Parameter(description = "Minimum group size") @Min(1)
            @RequestParam(required = false) Integer minGroupSize,
            @Parameter(description = "Maximum group size") @Min(1)
            @RequestParam(required = false) Integer maxGroupSize,
            @Parameter(description = "Minimum experience years") @Min(0)
            @RequestParam(required = false) Integer minExperience,
            @Parameter(description = "Page (0-based)") @Min(0)
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @Parameter(description = "Page size (max 50)") @Min(1) @Max(50)
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        return recommendationService.findPerformers(
                artFormId, lat, lng, radiusKm, minGroupSize, maxGroupSize, minExperience, page, size);
    }

    @Operation(summary = "Find upcoming festivals matching a performer's art forms and location")
    @GetMapping("/festivals")
    public ResponseEntity<List<FestivalRecommendationItem>> findFestivals(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Parameter(description = "Search radius in km (default 50, max 300)")
            @DecimalMin("0.1") @DecimalMax("300") @RequestParam(required = false) Double radiusKm) {
        List<FestivalRecommendationItem> result = recommendationService.findFestivals(currentUser, radiusKm);
        return ResponseEntity.ok(result);
    }
}
