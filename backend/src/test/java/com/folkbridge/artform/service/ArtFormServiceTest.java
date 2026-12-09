package com.folkbridge.artform.service;

import com.folkbridge.artform.dto.ArtFormCreateRequest;
import com.folkbridge.artform.dto.ArtFormDto;
import com.folkbridge.artform.entity.ArtForm;
import com.folkbridge.artform.repository.ArtFormRepository;
import com.folkbridge.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ArtFormService} with a mocked repository.
 */
class ArtFormServiceTest {

    private ArtForm artForm(Long id, String name) {
        ArtForm a = new ArtForm(name, "desc");
        a.setId(id);
        return a;
    }

    @Test
    @DisplayName("getAll returns all art forms")
    void getAll() {
        ArtFormRepository repo = mock(ArtFormRepository.class);
        when(repo.findAll()).thenReturn(List.of(artForm(1L, "Therukoothu"), artForm(2L, "Karagattam")));
        ArtFormService svc = new ArtFormService(repo);
        List<ArtFormDto> dtos = svc.getAll();
        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).name()).isEqualTo("Therukoothu");
    }

    @Test
    @DisplayName("create succeeds and persists")
    void create() {
        ArtFormRepository repo = mock(ArtFormRepository.class);
        when(repo.existsByName("Silambam")).thenReturn(false);
        ArtForm saved = artForm(1L, "Silambam");
        when(repo.save(new ArtForm("Silambam", "staff"))).thenReturn(saved);
        ArtFormService svc = new ArtFormService(repo);
        ArtFormDto dto = svc.create(new ArtFormCreateRequest("Silambam", "staff"));
        assertThat(dto.name()).isEqualTo("Silambam");
        verify(repo).save(new ArtForm("Silambam", "staff"));
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void createDuplicate() {
        ArtFormRepository repo = mock(ArtFormRepository.class);
        when(repo.existsByName("Therukoothu")).thenReturn(true);
        ArtFormService svc = new ArtFormService(repo);
        assertThatThrownBy(() -> svc.create(new ArtFormCreateRequest("Therukoothu", "x")))
                .isInstanceOf(com.folkbridge.common.exception.EmailAlreadyExistsException.class);
    }

    @Test
    @DisplayName("update modifies and persists")
    void update() {
        ArtFormRepository repo = mock(ArtFormRepository.class);
        ArtForm entity = artForm(1L, "Therukoothu");
        when(repo.findById(1L)).thenReturn(Optional.of(entity));
        when(repo.save(entity)).thenReturn(entity);
        ArtFormService svc = new ArtFormService(repo);
        ArtFormDto dto = svc.update(1L, new ArtFormCreateRequest("Therukoothu", "new desc"));
        assertThat(dto.description()).isEqualTo("new desc");
        verify(repo).save(entity);
    }

    @Test
    @DisplayName("update not found throws")
    void updateNotFound() {
        ArtFormRepository repo = mock(ArtFormRepository.class);
        when(repo.findById(9L)).thenReturn(Optional.empty());
        ArtFormService svc = new ArtFormService(repo);
        assertThatThrownBy(() -> svc.update(9L, new ArtFormCreateRequest("X", "x")))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
