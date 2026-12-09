package com.folkbridge.festival.repository;

import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.festival.entity.Festival;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@Transactional(readOnly = true)
public interface FestivalRepository extends JpaRepository<Festival, Long> {

    Optional<Festival> findByIdAndOrganizerId(Long festivalId, Long organizerId);

    /**
     * Upcoming festivals (end_date >= today) that list at least one of the given art forms.
     * Art forms are eagerly fetched so the recommendation service can read them within the transaction.
     */
    @Query("SELECT DISTINCT f FROM Festival f LEFT JOIN FETCH f.artForms af " +
            "WHERE af.id IN :artFormIds AND f.endDate >= :today")
    List<Festival> findUpcomingWithArtForms(@Param("artFormIds") Set<Long> artFormIds,
                                            @Param("today") LocalDate today);
}
