package com.folkbridge.recommendation.service;

import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.artform.repository.ArtFormRepository;
import com.folkbridge.auth.entity.User;
import com.folkbridge.config.RecommendationProperties;
import com.folkbridge.performer.entity.Performer;
import com.folkbridge.performer.repository.PerformerRepository;
import com.folkbridge.recommendation.dto.PerformerRecommendationItem;
import com.folkbridge.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link RecommendationService} with mocked repositories.
 * Covers filtering, scoring, sorting and pagination.
 */
class RecommendationServiceTest {

    private static final double SEARCH_LAT = 10.7905; // Trichy
    private static final double SEARCH_LNG = 78.7047;

    private Performer performer(Long id, String name, Integer groupSize, Integer experience,
                                boolean active, double lat, double lng) {
        User user = new User("user" + id + "@test.dev", "hash", User.Role.PERFORMER);
        user.setId(id);
        Performer p = new Performer(user, name, Performer.Type.INDIVIDUAL, groupSize, experience,
                "Trichy", BigDecimal.valueOf(lat), BigDecimal.valueOf(lng));
        p.setId(id);
        p.setActive(active);
        ArtForm artForm = new ArtForm();
        artForm.setId(100L);
        artForm.setName("Therukoothu");
        p.setArtForms(Set.of(artForm));
        return p;
    }

    private RecommendationService serviceWith(List<Performer> performers, Optional<ArtForm> artForm) {
        PerformerRepository repo = mock(PerformerRepository.class);
        when(repo.findByArtFormAndLocation(any(), any(), any(), any(), any()))
                .thenReturn(performers);
        ArtFormRepository afRepo = mock(ArtFormRepository.class);
        when(afRepo.findById(100L)).thenReturn(artForm);
        RecommendationProperties props = new RecommendationProperties(); // 0.5/0.3/0.2, cap 10
        ScoringService scoring = new ScoringService(props);
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
        return new RecommendationService(repo, afRepo, null, props, scoring, clock);
    }

    @Test
    @DisplayName("no performers returns an empty page")
    void noPerformers() {
        RecommendationService svc = serviceWith(List.of(), Optional.of(new ArtForm()));
        Page<PerformerRecommendationItem> page = svc.findPerformers(
                100L, SEARCH_LAT, SEARCH_LNG, 50.0, null, null, null, 0, 20);
        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("unknown art form throws")
    void unknownArtForm() {
        RecommendationService svc = serviceWith(List.of(), Optional.empty());
        assertThatThrownBy(() -> svc.findPerformers(
                999L, SEARCH_LAT, SEARCH_LNG, 50.0, null, null, null, 0, 20))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("performers within radius are included, outside radius excluded")
    void radiusFilter() {
        // P1 at search point (dist 0), P2 ~44 km away, P3 ~116 km away (Madurai) -> excluded
        List<Performer> performers = List.of(
                performer(1L, "Near", 3, 5, true, SEARCH_LAT, SEARCH_LNG),
                performer(2L, "Mid", 5, 5, true, SEARCH_LAT + 0.4, SEARCH_LNG),
                performer(3L, "Far", 5, 5, true, 9.9252, 78.1198) // Madurai
        );
        RecommendationService svc = serviceWith(performers, Optional.of(new ArtForm()));
        Page<PerformerRecommendationItem> page = svc.findPerformers(
                100L, SEARCH_LAT, SEARCH_LNG, 50.0, null, null, null, 0, 20);
        assertThat(page.getContent()).extracting(PerformerRecommendationItem::performerId)
                .containsExactly(1L, 2L);
        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("inactive performer is excluded")
    void inactiveExcluded() {
        List<Performer> performers = List.of(
                performer(1L, "Near", 3, 5, true, SEARCH_LAT, SEARCH_LNG),
                performer(2L, "Inactive", 5, 5, false, SEARCH_LAT, SEARCH_LNG)
        );
        RecommendationService svc = serviceWith(performers, Optional.of(new ArtForm()));
        Page<PerformerRecommendationItem> page = svc.findPerformers(
                100L, SEARCH_LAT, SEARCH_LNG, 50.0, null, null, null, 0, 20);
        assertThat(page.getContent()).extracting(PerformerRecommendationItem::performerId)
                .containsExactly(1L);
    }

    @Test
    @DisplayName("group size filters are applied")
    void groupSizeFilters() {
        List<Performer> performers = List.of(
                performer(1L, "Small", 3, 5, true, SEARCH_LAT, SEARCH_LNG),
                performer(2L, "Large", 5, 5, true, SEARCH_LAT + 0.1, SEARCH_LNG)
        );
        RecommendationService svc = serviceWith(performers, Optional.of(new ArtForm()));

        Page<PerformerRecommendationItem> max4 = svc.findPerformers(
                100L, SEARCH_LAT, SEARCH_LNG, 50.0, null, 4, null, 0, 20);
        assertThat(max4.getContent()).extracting(PerformerRecommendationItem::performerId)
                .containsExactly(1L);

        Page<PerformerRecommendationItem> min6 = svc.findPerformers(
                100L, SEARCH_LAT, SEARCH_LNG, 50.0, 6, null, null, 0, 20);
        assertThat(min6.getContent()).isEmpty();
    }

    @Test
    @DisplayName("minimum experience filter is applied")
    void minExperienceFilter() {
        List<Performer> performers = List.of(
                performer(1L, "Junior", 5, 1, true, SEARCH_LAT, SEARCH_LNG),
                performer(2L, "Senior", 5, 8, true, SEARCH_LAT + 0.1, SEARCH_LNG)
        );
        RecommendationService svc = serviceWith(performers, Optional.of(new ArtForm()));
        Page<PerformerRecommendationItem> page = svc.findPerformers(
                100L, SEARCH_LAT, SEARCH_LNG, 50.0, null, null, 5, 0, 20);
        assertThat(page.getContent()).extracting(PerformerRecommendationItem::performerId)
                .containsExactly(2L);
    }

    @Test
    @DisplayName("results are sorted by score desc, distance asc, id asc and paginated")
    void sortingAndPagination() {
        // P1 dist 0 highest score; P2 dist ~11 lower score
        List<Performer> performers = List.of(
                performer(2L, "Mid", 5, 5, true, SEARCH_LAT + 0.1, SEARCH_LNG),
                performer(1L, "Near", 3, 5, true, SEARCH_LAT, SEARCH_LNG)
        );
        RecommendationService svc = serviceWith(performers, Optional.of(new ArtForm()));

        Page<PerformerRecommendationItem> page0 = svc.findPerformers(
                100L, SEARCH_LAT, SEARCH_LNG, 50.0, null, null, null, 0, 1);
        assertThat(page0.getContent()).extracting(PerformerRecommendationItem::performerId)
                .containsExactly(1L);
        assertThat(page0.getTotalElements()).isEqualTo(2);

        Page<PerformerRecommendationItem> page1 = svc.findPerformers(
                100L, SEARCH_LAT, SEARCH_LNG, 50.0, null, null, null, 1, 1);
        assertThat(page1.getContent()).extracting(PerformerRecommendationItem::performerId)
                .containsExactly(2L);
    }

    @Test
    @DisplayName("match percent and distance km are populated")
    void computedFields() {
        List<Performer> performers = List.of(
                performer(1L, "Near", 3, 5, true, SEARCH_LAT, SEARCH_LNG)
        );
        RecommendationService svc = serviceWith(performers, Optional.of(new ArtForm()));
        Page<PerformerRecommendationItem> page = svc.findPerformers(
                100L, SEARCH_LAT, SEARCH_LNG, 50.0, null, null, null, 0, 20);
        PerformerRecommendationItem item = page.getContent().get(0);
        assertThat(item.distanceKm()).isEqualTo(0.0);
        assertThat(item.matchPercent()).isEqualTo(85); // 0.5*1 + 0.3*0.5 + 0.2*1 = 0.85
        assertThat(item.artForms()).containsExactly("Therukoothu");
        assertThat(item.type()).isEqualTo("INDIVIDUAL");
    }
}
