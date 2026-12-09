package com.folkbridge.performer.repository;

import com.folkbridge.performer.entity.Performer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional(readOnly = true)
public interface PerformerRepository extends JpaRepository<Performer, Long> {

    Optional<Performer> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    /**
     * Bounding-box prefilter: active performers who practise the given art form and whose
     * coordinates fall inside the search rectangle (exact Haversine filtering is done in the service).
     */
    @EntityGraph(attributePaths = "artForms")
    @Query("SELECT DISTINCT p FROM Performer p " +
            "JOIN p.artForms af " +
            "WHERE af.id = :artFormId " +
            "AND p.active = true " +
            "AND p.latitude BETWEEN :latMin AND :latMax " +
            "AND p.longitude BETWEEN :lngMin AND :lngMax")
    List<Performer> findByArtFormAndLocation(
            @Param("artFormId") Long artFormId,
            @Param("latMin") BigDecimal latMin,
            @Param("latMax") BigDecimal latMax,
            @Param("lngMin") BigDecimal lngMin,
            @Param("lngMax") BigDecimal lngMax);
}
