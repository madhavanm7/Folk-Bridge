package com.folkbridge.recommendation.service;

import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.artform.repository.ArtFormRepository;
import com.folkbridge.festival.entity.Festival;
import com.folkbridge.festival.repository.FestivalRepository;
import com.folkbridge.performer.entity.Performer;
import com.folkbridge.performer.repository.PerformerRepository;
import com.folkbridge.recommendation.dto.FestivalRecommendationItem;
import com.folkbridge.recommendation.dto.PerformerRecommendationItem;
import com.folkbridge.recommendation.util.GeoUtils;
import com.folkbridge.security.UserPrincipal;
import com.folkbridge.common.exception.ResourceNotFoundException;
import com.folkbridge.config.RecommendationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Recommendation engine.
 * Steps: art-form + active filter, bounding-box SQL prefilter, exact Haversine in GeoUtils,
 * optional group-size/experience filters, weighted scoring, sort (score desc, distance asc, id asc),
 * paginate after sorting. Weights come from {@link RecommendationProperties}.
 */
@Service
@Transactional(readOnly = true)
public class RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);

    private final PerformerRepository performerRepository;
    private final ArtFormRepository artFormRepository;
    private final FestivalRepository festivalRepository;
    private final RecommendationProperties props;
    private final ScoringService scoringService;
    private final Clock clock;

    public RecommendationService(PerformerRepository performerRepository,
                                 ArtFormRepository artFormRepository,
                                 FestivalRepository festivalRepository,
                                 RecommendationProperties props,
                                 ScoringService scoringService,
                                 Clock clock) {
        this.performerRepository = performerRepository;
        this.artFormRepository = artFormRepository;
        this.festivalRepository = festivalRepository;
        this.props = props;
        this.scoringService = scoringService;
        this.clock = clock;
    }

    /**
     * Find performers matching an art form within a radius, scored and paginated.
     */
    public Page<PerformerRecommendationItem> findPerformers(Long artFormId, Double lat, Double lng,
                                                            Double radiusKm, Integer minGroupSize,
                                                            Integer maxGroupSize, Integer minExperience,
                                                            Integer page, Integer size) {
        artFormRepository.findById(artFormId)
                .orElseThrow(() -> new ResourceNotFoundException("Art form not found: " + artFormId));

        double radius = (radiusKm != null) ? radiusKm : props.getDefaultRadiusKm();
        if (radius > props.getMaxRadiusKm()) {
            throw new IllegalArgumentException("radiusKm must not exceed " + props.getMaxRadiusKm());
        }
        if (minGroupSize != null && maxGroupSize != null && minGroupSize > maxGroupSize) {
            throw new IllegalArgumentException("minGroupSize must not exceed maxGroupSize");
        }

        int pageNum = (page != null) ? page : 0;
        int s = (size != null) ? size : props.getDefaultPageSize();
        if (s > props.getMaxPageSize()) {
            s = props.getMaxPageSize();
        }

        GeoUtils.BoundingBox box = GeoUtils.boundingBox(lat, lng, radius);
        List<Performer> candidates = performerRepository.findByArtFormAndLocation(
                artFormId,
                BigDecimal.valueOf(box.latMin()), BigDecimal.valueOf(box.latMax()),
                BigDecimal.valueOf(box.lonMin()), BigDecimal.valueOf(box.lonMax()));

        List<ScoredPerformer> scored = candidates.stream()
                .map(p -> score(p, lat, lng, radius, minGroupSize, maxGroupSize, minExperience))
                .filter(Objects::nonNull)
                .sorted(Comparator
                        .comparingDouble((ScoredPerformer sp) -> -sp.score)
                        .thenComparingDouble(sp -> sp.distance)
                        .thenComparingLong(sp -> sp.performer.getId()))
                .toList();

        int total = scored.size();
        long start = (long) pageNum * s;
        List<ScoredPerformer> pageContent;
        if (start >= total) {
            pageContent = List.of();
        } else {
            long end = Math.min(start + s, total);
            pageContent = scored.subList((int) start, (int) end);
        }

        List<PerformerRecommendationItem> content = pageContent.stream()
                .map(this::toDto)
                .toList();

        return new PageImpl<>(content, PageRequest.of(pageNum, s), total);
    }

    /**
     * Reverse search: performer's art forms + location &#8594; upcoming festivals within radius.
     */
    public List<FestivalRecommendationItem> findFestivals(UserPrincipal currentUser, Double radiusKm) {
        double radius = (radiusKm != null) ? radiusKm : props.getDefaultRadiusKm();
        if (radius > props.getMaxRadiusKm()) {
            throw new IllegalArgumentException("radiusKm must not exceed " + props.getMaxRadiusKm());
        }

        Performer performer = performerRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Performer profile not found for user " + currentUser.getId()));

    Set<ArtForm> performerArtForms = performer.getArtForms();
        if (performerArtForms.isEmpty()) {
            return List.of();
        }
        Set<Long> artFormIds = performerArtForms.stream()
                .map(ArtForm::getId)
                .collect(Collectors.toSet());

        LocalDate today = LocalDate.now(clock);
        List<Festival> festivals = festivalRepository.findUpcomingWithArtForms(artFormIds, today);

        double plat = performer.getLatitude().doubleValue();
        double plng = performer.getLongitude().doubleValue();

        return festivals.stream()
                .map(f -> scoreFestival(f, plat, plng, radius))
                .filter(Objects::nonNull)
                .sorted(Comparator
                        .comparing(FestivalRecommendationItem::startDate)
                        .thenComparingDouble(FestivalRecommendationItem::distanceKm))
                .toList();
    }

    private ScoredPerformer score(Performer p, double lat, double lng, double radius,
                                  Integer minGroupSize, Integer maxGroupSize, Integer minExperience) {
        if (!p.isActive()) {
            return null;
        }
        double dist = GeoUtils.haversineKm(lat, lng,
                p.getLatitude().doubleValue(), p.getLongitude().doubleValue());
        if (dist > radius) {
            return null;
        }
        if (minGroupSize != null && p.getGroupSize() < minGroupSize) {
            return null;
        }
        if (maxGroupSize != null && p.getGroupSize() > maxGroupSize) {
            return null;
        }
        if (minExperience != null && p.getExperienceYears() < minExperience) {
            return null;
        }

        double distanceScore = scoringService.distanceScore(dist, radius);
        double experienceScore = scoringService.experienceScore(p.getExperienceYears());
        double groupFitScore = scoringService.groupFitScore(p.getGroupSize(), minGroupSize, maxGroupSize);
        double score = scoringService.score(distanceScore, experienceScore, groupFitScore);
        int matchPercent = scoringService.matchPercent(score);

        return new ScoredPerformer(p, dist, score, matchPercent);
    }

    private FestivalRecommendationItem scoreFestival(Festival f, double plat, double plng, double radius) {
        double dist = GeoUtils.haversineKm(plat, plng,
                f.getLatitude().doubleValue(), f.getLongitude().doubleValue());
        if (dist > radius) {
            return null;
        }
        List<String> artForms = f.getArtForms().stream()
                .map(ArtForm::getName)
                .sorted()
                .collect(Collectors.toList());
        return new FestivalRecommendationItem(
                f.getId(), f.getName(), f.getDistrict(),
                f.getLatitude(), f.getLongitude(),
                f.getStartDate(), f.getEndDate(),
                artForms, round1(dist));
    }

    private PerformerRecommendationItem toDto(ScoredPerformer sp) {
        Performer p = sp.performer;
        List<String> artForms = p.getArtForms().stream()
                .map(ArtForm::getName)
                .sorted()
                .collect(Collectors.toList());
        return new PerformerRecommendationItem(
                p.getId(), p.getDisplayName(), p.getType().name(),
                p.getGroupSize(), p.getExperienceYears(), p.getDistrict(),
                p.getLatitude(), p.getLongitude(),
                artForms, round1(sp.distance), sp.matchPercent);
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private record ScoredPerformer(Performer performer, double distance, double score, int matchPercent) {
    }
}
