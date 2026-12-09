package com.folkbridge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Recommendation engine configuration (weights, defaults, limits).
 * Values live here, never hardcoded in the service layer.
 */
@ConfigurationProperties("folkbridge.recommendation")
public class RecommendationProperties {

    private int defaultRadiusKm = 50;
    private int maxRadiusKm = 300;
    private int defaultPageSize = 20;
    private int maxPageSize = 50;
    private int experienceCapYears = 10;
    private Weights weights = new Weights();

    public int getDefaultRadiusKm() {
        return defaultRadiusKm;
    }

    public void setDefaultRadiusKm(int defaultRadiusKm) {
        this.defaultRadiusKm = defaultRadiusKm;
    }

    public int getMaxRadiusKm() {
        return maxRadiusKm;
    }

    public void setMaxRadiusKm(int maxRadiusKm) {
        this.maxRadiusKm = maxRadiusKm;
    }

    public int getDefaultPageSize() {
        return defaultPageSize;
    }

    public void setDefaultPageSize(int defaultPageSize) {
        this.defaultPageSize = defaultPageSize;
    }

    public int getMaxPageSize() {
        return maxPageSize;
    }

    public void setMaxPageSize(int maxPageSize) {
        this.maxPageSize = maxPageSize;
    }

    public int getExperienceCapYears() {
        return experienceCapYears;
    }

    public void setExperienceCapYears(int experienceCapYears) {
        this.experienceCapYears = experienceCapYears;
    }

    public Weights getWeights() {
        return weights;
    }

    public void setWeights(Weights weights) {
        this.weights = weights;
    }

    public static class Weights {
        private double distance = 0.5;
        private double experience = 0.3;
        private double group = 0.2;

        public double getDistance() {
            return distance;
        }

        public void setDistance(double distance) {
            this.distance = distance;
        }

        public double getExperience() {
            return experience;
        }

        public void setExperience(double experience) {
            this.experience = experience;
        }

        public double getGroup() {
            return group;
        }

        public void setGroup(double group) {
            this.group = group;
        }
    }
}
