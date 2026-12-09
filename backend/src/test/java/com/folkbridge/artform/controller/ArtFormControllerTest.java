package com.folkbridge.artform.controller;

import com.folkbridge.artform.dto.ArtFormCreateRequest;
import com.folkbridge.artform.dto.ArtFormDto;
import com.folkbridge.artform.service.ArtFormService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Plain unit test for {@link ArtFormController} (no Spring context).
 */
class ArtFormControllerTest {

    @Test
    @DisplayName("getAll returns art forms")
    void getAll() {
        ArtFormService service = mock(ArtFormService.class);
        when(service.getAll()).thenReturn(List.of(
                new ArtFormDto(1L, "Therukoothu", "d"),
                new ArtFormDto(2L, "Karagattam", "d")));
        ArtFormController controller = new ArtFormController(service);
        ResponseEntity<List<ArtFormDto>> res = controller.getAll();
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody()).hasSize(2);
    }

    @Test
    @DisplayName("create delegates to service")
    void create() {
        ArtFormService service = mock(ArtFormService.class);
        when(service.create(new ArtFormCreateRequest("Silambam", "staff")))
                .thenReturn(new ArtFormDto(3L, "Silambam", "staff"));
        ArtFormController controller = new ArtFormController(service);
        ResponseEntity<ArtFormDto> res = controller.create(new ArtFormCreateRequest("Silambam", "staff"));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().name()).isEqualTo("Silambam");
    }

    @Test
    @DisplayName("update delegates to service")
    void update() {
        ArtFormService service = mock(ArtFormService.class);
        when(service.update(1L, new ArtFormCreateRequest("Therukoothu", "new desc")))
                .thenReturn(new ArtFormDto(1L, "Therukoothu", "new desc"));
        ArtFormController controller = new ArtFormController(service);
        ResponseEntity<ArtFormDto> res = controller.update(1L, new ArtFormCreateRequest("Therukoothu", "new desc"));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().description()).isEqualTo("new desc");
    }
}
