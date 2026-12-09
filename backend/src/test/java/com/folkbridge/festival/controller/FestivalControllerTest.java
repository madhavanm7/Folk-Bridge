package com.folkbridge.festival.controller;

import com.folkbridge.festival.dto.FestivalDto;
import com.folkbridge.festival.dto.FestivalCreateRequest;
import com.folkbridge.festival.service.FestivalService;
import com.folkbridge.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Plain unit test for {@link FestivalController} (no Spring context).
 */
class FestivalControllerTest {

    @Test
    @DisplayName("create returns the created festival")
    void create() {
        FestivalService service = mock(FestivalService.class);
        FestivalDto dto = new FestivalDto(1L, 1L, "Heritage Festivals", "Temple Fest", "desc", "Trichy",
                BigDecimal.TEN, BigDecimal.TEN, LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 12),
                List.of("Therukoothu"));
        when(service.create(any(), any())).thenReturn(dto);
        FestivalController controller = new FestivalController(service);
        ResponseEntity<FestivalDto> res = controller.create(
                new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true),
                new FestivalCreateRequest("Temple Fest", "desc", "Trichy", BigDecimal.TEN, BigDecimal.TEN,
                        LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 12), Set.of()));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().name()).isEqualTo("Temple Fest");
    }

    @Test
    @DisplayName("getAll returns a page")
    void getAll() {
        FestivalService service = mock(FestivalService.class);
        Page<FestivalDto> page = new PageImpl<>(List.of(new FestivalDto(1L, 1L, "Org", "Temple Fest", "d", "Trichy",
                BigDecimal.TEN, BigDecimal.TEN, LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 12), List.of())),
                PageRequest.of(0, 20), 1);
        when(service.getAll(0, 20)).thenReturn(page);
        FestivalController controller = new FestivalController(service);
        ResponseEntity<Page<FestivalDto>> res = controller.getAll(0, 20);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("getById returns the festival")
    void getById() {
        FestivalService service = mock(FestivalService.class);
        when(service.getById(1L)).thenReturn(new FestivalDto(1L, 1L, "Org", "Temple Fest", "d", "Trichy",
                BigDecimal.TEN, BigDecimal.TEN, LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 12), List.of()));
        FestivalController controller = new FestivalController(service);
        ResponseEntity<FestivalDto> res = controller.getById(1L);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("update delegates to service")
    void update() {
        FestivalService service = mock(FestivalService.class);
        when(service.update(any(), any(), any())).thenReturn(new FestivalDto(1L, 1L, "Org", "X", "d", "Trichy",
                        BigDecimal.TEN, BigDecimal.TEN, LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 3), List.of()));
        FestivalController controller = new FestivalController(service);
        ResponseEntity<FestivalDto> res = controller.update(1L,
                new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true),
                new FestivalCreateRequest("X", "d", "Trichy", BigDecimal.TEN, BigDecimal.TEN,
                        LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 3), Set.of()));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("delete returns no content")
    void delete() {
        FestivalService service = mock(FestivalService.class);
        FestivalController controller = new FestivalController(service);
        ResponseEntity<Void> res = controller.delete(1L, new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }
}
