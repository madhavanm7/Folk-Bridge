package com.folkbridge.recommendation.controller;

import com.folkbridge.recommendation.dto.PerformerRecommendationItem;
import com.folkbridge.recommendation.service.RecommendationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Plain unit test for {@link RecommendationController} (no Spring context).
 */
class RecommendationControllerTest {

    @Test
    @DisplayName("findPerformers returns the service page")
    void findPerformers() {
        RecommendationService service = mock(RecommendationService.class);
        PerformerRecommendationItem item = new PerformerRecommendationItem(
                1L, "Near", "INDIVIDUAL", 3, 5, "Trichy",
                BigDecimal.valueOf(10.7905), BigDecimal.valueOf(78.7047),
                List.of("Therukoothu"), 0.0, 85);
        when(service.findPerformers(1L, 10.7905, 78.7047, 50.0, null, null, null, 0, 20))
                .thenReturn(new PageImpl<>(List.of(item), PageRequest.of(0, 20), 1));
        RecommendationController controller = new RecommendationController(service);
        org.springframework.data.domain.Page<PerformerRecommendationItem> page = controller.findPerformers(
                1L, 10.7905, 78.7047, 50.0, null, null, null, 0, 20);
        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0)).isEqualTo(item);
        assertThat(page.getTotalElements()).isEqualTo(1);
    }
}
