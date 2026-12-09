package com.folkbridge.recommendation.service;

import com.folkbridge.config.RecommendationProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link ScoringService}. Pure logic — no Spring, no I/O.
 */
class ScoringServiceTest {

    private RecommendationProperties props() {
        RecommendationProperties p = new RecommendationProperties();
        p.getWeights().setDistance(0.5);
        p.getWeights().setExperience(0.3);
        p.getWeights().setGroup(0.2);
        p.setExperienceCapYears(10);
        return p;
    }

    @Test
    @DisplayName("distance score is 1 at the centre and 0 at the radius edge")
    void distanceScore() {
        ScoringService s = new ScoringService(props());
        assertThat(s.distanceScore(0.0, 50.0)).isEqualTo(1.0);
        assertThat(s.distanceScore(25.0, 50.0)).isEqualTo(0.5);
        assertThat(s.distanceScore(50.0, 50.0)).isEqualTo(0.0);
        assertThat(s.distanceScore(10.0, 100.0)).isEqualTo(0.9);
    }

    @Test
    @DisplayName("experience score caps at the configured cap (10 years)")
    void experienceScoreCaps() {
        ScoringService s = new ScoringService(props());
        assertThat(s.experienceScore(0)).isEqualTo(0.0);
        assertThat(s.experienceScore(5)).isEqualTo(0.5);
        assertThat(s.experienceScore(10)).isEqualTo(1.0);
        assertThat(s.experienceScore(25)).isEqualTo(1.0);
    }

    @Test
    @DisplayName("group fit score: no range -> 1, in range -> 1, out of range -> 0.5")
    void groupFitScore() {
        ScoringService s = new ScoringService(props());
        assertThat(s.groupFitScore(3, null, null)).isEqualTo(1.0);
        assertThat(s.groupFitScore(5, 1, 10)).isEqualTo(1.0);
        assertThat(s.groupFitScore(1, 1, 10)).isEqualTo(1.0);
        assertThat(s.groupFitScore(10, 1, 10)).isEqualTo(1.0);
        assertThat(s.groupFitScore(12, 1, 10)).isEqualTo(0.5);
        assertThat(s.groupFitScore(0, 1, 10)).isEqualTo(0.5);
        // one-sided ranges
        assertThat(s.groupFitScore(5, 3, null)).isEqualTo(1.0);
        assertThat(s.groupFitScore(2, 3, null)).isEqualTo(0.5);
        assertThat(s.groupFitScore(5, null, 4)).isEqualTo(0.5);
    }

    @Test
    @DisplayName("weighted score combines components; matchPercent rounds to nearest percent")
    void scoreAndMatchPercent() {
        ScoringService s = new ScoringService(props());
        assertThat(s.score(1.0, 1.0, 1.0)).isEqualTo(1.0);
        assertThat(s.score(0.0, 0.0, 0.0)).isEqualTo(0.0);
        // 0.5*1 + 0.3*0 + 0.2*0 = 0.5 -> 50%
        assertThat(s.matchPercent(s.score(1.0, 0.0, 0.0))).isEqualTo(50);
        // 0.5*0 + 0.3*1 + 0.2*0 = 0.3 -> 30%
        assertThat(s.matchPercent(s.score(0.0, 1.0, 0.0))).isEqualTo(30);
        // 0.876 -> 88%
        assertThat(s.matchPercent(0.876)).isEqualTo(88);
        assertThat(s.matchPercent(0.875)).isEqualTo(88); // banker's? round half up -> 88
        assertThat(s.matchPercent(0.004)).isEqualTo(0);
    }

    @Test
    @DisplayName("changing weights changes the resulting score")
    void changingWeightsChangesRanking() {
        RecommendationProperties p = new RecommendationProperties();
        p.getWeights().setDistance(1.0);
        p.getWeights().setExperience(0.0);
        p.getWeights().setGroup(0.0);
        p.setExperienceCapYears(10);
        ScoringService distanceOnly = new ScoringService(p);
        assertThat(distanceOnly.score(1.0, 0.0, 0.0)).isEqualTo(1.0);
        assertThat(distanceOnly.score(0.0, 1.0, 1.0)).isEqualTo(0.0);
    }
}
