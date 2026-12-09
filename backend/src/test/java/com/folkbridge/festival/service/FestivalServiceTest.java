package com.folkbridge.festival.service;

import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.artform.repository.ArtFormRepository;
import com.folkbridge.auth.entity.User;
import com.folkbridge.common.exception.ResourceNotFoundException;
import com.folkbridge.festival.dto.FestivalDto;
import com.folkbridge.festival.dto.FestivalCreateRequest;
import com.folkbridge.festival.entity.Festival;
import com.folkbridge.festival.repository.FestivalRepository;
import com.folkbridge.organizer.entity.Organizer;
import com.folkbridge.organizer.repository.OrganizerRepository;
import com.folkbridge.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FestivalService} with mocked repositories.
 */
class FestivalServiceTest {

    private Organizer organizer(Long id) {
        User user = new User("o@test.dev", "hash", User.Role.ORGANIZER);
        user.setId(id);
        Organizer o = new Organizer(user, "Heritage Festivals", "Trichy", "phone");
        o.setId(id);
        return o;
    }

    private Festival festival(Long id, Organizer organizer) {
        Festival f = new Festival(organizer, "Temple Fest", "desc", "Trichy",
                BigDecimal.valueOf(10.7905), BigDecimal.valueOf(78.7047),
                LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 12));
        f.setId(id);
        return f;
    }

    @Test
    @DisplayName("create succeeds for the authenticated organizer")
    void create() {
        Organizer org = organizer(1L);
        OrganizerRepository orRepo = mock(OrganizerRepository.class);
        when(orRepo.findByUserId(1L)).thenReturn(Optional.of(org));
        ArtFormRepository afRepo = mock(ArtFormRepository.class);
        ArtForm af = new ArtForm("Therukoothu", "d");
        af.setId(1L);
        when(afRepo.findById(1L)).thenReturn(Optional.of(af));
        FestivalRepository fRepo = mock(FestivalRepository.class);
        Festival saved = festival(1L, org);
        when(fRepo.save(any())).thenReturn(saved);
        FestivalService svc = new FestivalService(fRepo, orRepo, afRepo);
        UserPrincipal up = new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true);
        FestivalDto dto = svc.create(up, new FestivalCreateRequest(
                "Temple Fest", "desc", "Trichy",
                BigDecimal.valueOf(10.7905), BigDecimal.valueOf(78.7047),
                LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 12),
                Set.of(1L)));
        assertThat(dto.name()).isEqualTo("Temple Fest");
        assertThat(dto.organizerId()).isEqualTo(1L);
        verify(fRepo).save(any());
    }

    @Test
    @DisplayName("create rejects endDate before startDate")
    void createBadDates() {
        OrganizerRepository orRepo = mock(OrganizerRepository.class);
        when(orRepo.findByUserId(1L)).thenReturn(Optional.of(organizer(1L)));
        FestivalService svc = new FestivalService(mock(FestivalRepository.class), orRepo, mock(ArtFormRepository.class));
        UserPrincipal up = new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true);
        assertThatThrownBy(() -> svc.create(up, new FestivalCreateRequest(
                "X", "d", "Trichy",
                BigDecimal.TEN, BigDecimal.TEN,
                LocalDate.of(2027, 1, 12), LocalDate.of(2027, 1, 10),
                Set.of())))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("getAll returns a page")
    void getAll() {
        FestivalRepository fRepo = mock(FestivalRepository.class);
        when(fRepo.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(festival(1L, organizer(1L))), PageRequest.of(0, 20), 1));
        FestivalService svc = new FestivalService(fRepo, mock(OrganizerRepository.class), mock(ArtFormRepository.class));
        var page = svc.getAll(0, 20);
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).name()).isEqualTo("Temple Fest");
    }

    @Test
    @DisplayName("getById returns the festival")
    void getById() {
        FestivalRepository fRepo = mock(FestivalRepository.class);
        when(fRepo.findById(1L)).thenReturn(Optional.of(festival(1L, organizer(1L))));
        FestivalService svc = new FestivalService(fRepo, mock(OrganizerRepository.class), mock(ArtFormRepository.class));
        FestivalDto dto = svc.getById(1L);
        assertThat(dto.name()).isEqualTo("Temple Fest");
    }

    @Test
    @DisplayName("getById not found throws")
    void getByIdNotFound() {
        FestivalRepository fRepo = mock(FestivalRepository.class);
        when(fRepo.findById(9L)).thenReturn(Optional.empty());
        FestivalService svc = new FestivalService(fRepo, mock(OrganizerRepository.class), mock(ArtFormRepository.class));
        assertThatThrownBy(() -> svc.getById(9L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("update succeeds only for the owner")
    void updateOwner() {
        Organizer org = organizer(1L);
        FestivalRepository fRepo = mock(FestivalRepository.class);
        when(fRepo.findByIdAndOrganizerId(1L, 1L)).thenReturn(Optional.of(festival(1L, org)));
        OrganizerRepository orRepo = mock(OrganizerRepository.class);
        when(orRepo.findByUserId(1L)).thenReturn(Optional.of(org));
        ArtFormRepository afRepo = mock(ArtFormRepository.class);
        when(afRepo.findById(any())).thenReturn(java.util.Optional.empty());
        FestivalService svc = new FestivalService(fRepo, orRepo, afRepo);
        UserPrincipal up = new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true);
        when(fRepo.save(any())).thenReturn(festival(1L, org));
        svc.update(1L, up, new FestivalCreateRequest(
                "Renamed", "d", "Trichy",
                BigDecimal.TEN, BigDecimal.TEN,
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 3),
                Set.of()));
        verify(fRepo).save(any());
    }

    @Test
    @DisplayName("update rejects non-owner")
    void updateNotOwner() {
        FestivalRepository fRepo = mock(FestivalRepository.class);
        when(fRepo.findByIdAndOrganizerId(1L, 9L)).thenReturn(Optional.empty());
        OrganizerRepository orRepo = mock(OrganizerRepository.class);
        FestivalService svc = new FestivalService(fRepo, orRepo, mock(ArtFormRepository.class));
        UserPrincipal up = new UserPrincipal(9L, "other@test.dev", "hash", "ORGANIZER", true);
        assertThatThrownBy(() -> svc.update(1L, up, new FestivalCreateRequest(
                "X", "d", "Trichy",
                BigDecimal.TEN, BigDecimal.TEN,
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 3),
                Set.of())))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("delete succeeds only for the owner")
    void deleteOwner() {
        Organizer org = organizer(1L);
        FestivalRepository fRepo = mock(FestivalRepository.class);
        when(fRepo.findByIdAndOrganizerId(1L, 1L)).thenReturn(Optional.of(festival(1L, org)));
        OrganizerRepository orRepo = mock(OrganizerRepository.class);
        when(orRepo.findByUserId(1L)).thenReturn(Optional.of(org));
        FestivalService svc = new FestivalService(fRepo, orRepo, mock(ArtFormRepository.class));
        UserPrincipal up = new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true);
        svc.delete(1L, up);
        verify(fRepo).delete(festival(1L, org));
    }
}
