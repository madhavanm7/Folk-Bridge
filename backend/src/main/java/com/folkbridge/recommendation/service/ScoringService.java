package com.folkbridge.recommendation.service;

import com.folkbridge.config.RecommendationProperties;

/**
 * Pure scoring logic for the recommendation engine.
 * All score components live in [0, 1]; weights come from {@link RecommendationProperties}.
 * No Spring, no I/O — trivially unit-testable.
 */
public class ScoringService {

    private final RecommendationProperties props;

    public ScoringService(RecommendationProperties props) {
        this.props = props;
    }

    /**
     * {@code 1 - distance / radius}; 1 at the centre, 0 at the radius edge.
     */
    public double distanceScore(double distance, double radius) {
        return 1.0 - distance / radius;
    }

    /**
     * {@code min(experienceYears / cap, 1)}; full marks at {@code cap} years.
     */
    public double experienceScore(int experienceYears) {
        return Math.min(experienceYears / (double) props.getExperienceCapYears(), 1.0);
    }

    /**
     * 1.0 when no group-size range is given or the size falls within it; 0.5 otherwise.
     */
    public double groupFitScore(Integer groupSize, Integer minGroupSize, Integer maxGroupSize) {
        if (minGroupSize == null && maxGroupSize == null) {
            return 1.0;
        }
        int lo = (minGroupSize == null) ? 0 : minGroupSize;
        int hi = (maxGroupSize == null) ? Integer.MAX_VALUE : maxGroupSize;
        return (groupSize >= lo && groupSize <= hi) ? 1.0 : 0.5;
    }

    /**
     * Weighted sum of the three [0, 1] components.
     */
    public double score(double distanceScore, double experienceScore, double groupFitScore) {
        return props.getWeights().getDistance() * distanceScore
                + props.getWeights().getExperience() * experienceScore
                + props.getWeights().getGroup() * groupFitScore;
    }

    /**
     * {@code round(score * 100)} as an integer percentage.
     */
    public int matchPercent(double score) {
        return (int) Math.round(score * 100.0);
    }
}
