package com.folkbridge.performer.service;

import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.artform.repository.ArtFormRepository;
import com.folkbridge.auth.entity.User;
import com.folkbridge.common.exception.ResourceNotFoundException;
import com.folkbridge.performer.dto.PerformerMeDto;
import com.folkbridge.performer.dto.PerformerUpdateRequest;
import com.folkbridge.performer.entity.Performer;
import com.folkbridge.performer.repository.PerformerRepository;
import com.folkbridge.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link PerformerService} with mocked repositories.
 */
class PerformerServiceTest {

    private User user(Long id, String email, User.Role role) {
        User u = new User(email, "hash", role);
        u.setId(id);
        return u;
    }

    private Performer performer(Long id, User user, String displayName) {
        Performer p = new Performer(user, displayName, Performer.Type.INDIVIDUAL, 3, 5,
                "Trichy", BigDecimal.valueOf(10.7905), BigDecimal.valueOf(78.7047));
        p.setId(id);
        ArtForm af = new ArtForm(); af.setId(1L); af.setName("Therukoothu");
        p.setArtForms(Set.of(af));
        return p;
    }

    @Test
    @DisplayName("getMe returns the linked performer profile")
    void getMe() {
        User user = user(1L, "a@test.dev", User.Role.PERFORMER);
        Performer p = performer(1L, user, "Near");
        PerformerRepository repo = mock(PerformerRepository.class);
        when(repo.findByUserId(1L)).thenReturn(Optional.of(p));
        PerformerService svc = new PerformerService(repo, mock(ArtFormRepository.class));
        UserPrincipal up = new UserPrincipal(1L, "a@test.dev", "hash", "PERFORMER", true);
        PerformerMeDto dto = svc.getMe(up);
        assertThat(dto.displayName()).isEqualTo("Near");
        assertThat(dto.phone()).isEqualTo(p.getPhone());
    }

    @Test
    @DisplayName("updateMe updates fields and art forms")
    void updateMe() {
        User user = user(1L, "a@test.dev", User.Role.PERFORMER);
        Performer p = performer(1L, user, "Near");
        PerformerRepository repo = mock(PerformerRepository.class);
        when(repo.findByUserId(1L)).thenReturn(Optional.of(p));
        when(repo.save(p)).thenReturn(p);
        ArtFormRepository afRepo = mock(ArtFormRepository.class);
        ArtForm af = new ArtForm(); af.setId(2L); af.setName("Karagattam");
        when(afRepo.findById(2L)).thenReturn(java.util.Optional.of(af));
        PerformerService svc = new PerformerService(repo, afRepo);
        UserPrincipal up = new UserPrincipal(1L, "a@test.dev", "hash", "PERFORMER", true);
        PerformerUpdateRequest req = new PerformerUpdateRequest(
                "Updated", "GROUP", 6, 10, "Madurai",
                BigDecimal.valueOf(9.9252), BigDecimal.valueOf(78.1198),
                "bio", "phone", "image", Set.of(2L));
        PerformerMeDto dto = svc.updateMe(up, req);
        assertThat(dto.displayName()).isEqualTo("Updated");
        assertThat(dto.type()).isEqualTo("GROUP");
        assertThat(dto.artForms()).containsExactly("Karagattam");
        verify(repo).save(p);
    }

    @Test
    @DisplayName("getMe throws when no profile exists")
    void getMeNotFound() {
        PerformerRepository repo = mock(PerformerRepository.class);
        when(repo.findByUserId(1L)).thenReturn(Optional.empty());
        PerformerService svc = new PerformerService(repo, mock(ArtFormRepository.class));
        UserPrincipal up = new UserPrincipal(1L, "a@test.dev", "hash", "PERFORMER", true);
        assertThatThrownBy(() -> svc.getMe(up))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getPerformer omits phone unless includePhone")
    void getPerformerPhone() {
        User user = user(1L, "a@test.dev", User.Role.PERFORMER);
        Performer p = performer(1L, user, "Near");
        p.setPhone("secret-phone");
        PerformerRepository repo = mock(PerformerRepository.class);
        when(repo.findById(1L)).thenReturn(Optional.of(p));
        PerformerService svc = new PerformerService(repo, mock(ArtFormRepository.class));
        assertThat(svc.getPerformer(1L, false).phone()).isNull();
        assertThat(svc.getPerformer(1L, true).phone()).isEqualTo("secret-phone");
    }
}
