package com.folkbridge.organizer.service;

import com.folkbridge.auth.entity.User;
import com.folkbridge.common.exception.ResourceNotFoundException;
import com.folkbridge.organizer.dto.OrganizerMeDto;
import com.folkbridge.organizer.dto.OrganizerUpdateRequest;
import com.folkbridge.organizer.entity.Organizer;
import com.folkbridge.organizer.repository.OrganizerRepository;
import com.folkbridge.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link OrganizerService} with a mocked repository.
 */
class OrganizerServiceTest {

    @Test
    @DisplayName("getMe returns the linked organizer profile")
    void getMe() {
        User user = new User("o@test.dev", "hash", User.Role.ORGANIZER);
        user.setId(1L);
        Organizer o = new Organizer(user, "Heritage Festivals", "Trichy", "phone");
        o.setId(1L);
        OrganizerRepository repo = mock(OrganizerRepository.class);
        when(repo.findByUserId(1L)).thenReturn(Optional.of(o));
        OrganizerService svc = new OrganizerService(repo);
        UserPrincipal up = new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true);
        OrganizerMeDto dto = svc.getMe(up);
        assertThat(dto.organizationName()).isEqualTo("Heritage Festivals");
        assertThat(dto.phone()).isEqualTo("phone");
    }

    @Test
    @DisplayName("updateMe updates and persists")
    void updateMe() {
        User user = new User("o@test.dev", "hash", User.Role.ORGANIZER);
        user.setId(1L);
        Organizer o = new Organizer(user, "Heritage Festivals", "Trichy", "phone");
        o.setId(1L);
        OrganizerRepository repo = mock(OrganizerRepository.class);
        when(repo.findByUserId(1L)).thenReturn(Optional.of(o));
        when(repo.save(o)).thenReturn(o);
        OrganizerService svc = new OrganizerService(repo);
        UserPrincipal up = new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true);
        OrganizerMeDto dto = svc.updateMe(up, new OrganizerUpdateRequest("New Org", "Madurai", "newphone"));
        assertThat(dto.organizationName()).isEqualTo("New Org");
        assertThat(dto.district()).isEqualTo("Madurai");
        verify(repo).save(o);
    }

    @Test
    @DisplayName("getMe throws when no profile exists")
    void getMeNotFound() {
        OrganizerRepository repo = mock(OrganizerRepository.class);
        when(repo.findByUserId(1L)).thenReturn(Optional.empty());
        OrganizerService svc = new OrganizerService(repo);
        UserPrincipal up = new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true);
        assertThatThrownBy(() -> svc.getMe(up))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
