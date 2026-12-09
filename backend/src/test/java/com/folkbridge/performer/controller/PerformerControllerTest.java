package com.folkbridge.performer.controller;

import com.folkbridge.performer.dto.PerformerDto;
import com.folkbridge.performer.dto.PerformerMeDto;
import com.folkbridge.performer.dto.PerformerUpdateRequest;
import com.folkbridge.performer.service.PerformerService;
import com.folkbridge.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Plain unit test for {@link PerformerController} (no Spring context).
 */
class PerformerControllerTest {

    @Test
    @DisplayName("getMe returns own profile")
    void getMe() {
        PerformerService service = mock(PerformerService.class);
        PerformerMeDto dto = new PerformerMeDto(1L, 1L, "a@test.dev", "PERFORMER", "Near", "INDIVIDUAL",
                3, 5, "Trichy", null, null, java.util.List.of(), "bio", "phone", "img", true);
        when(service.getMe(any())).thenReturn(dto);
        PerformerController controller = new PerformerController(service);
        ResponseEntity<PerformerMeDto> res = controller.getMe(new UserPrincipal(1L, "a@test.dev", "hash", "PERFORMER", true));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().displayName()).isEqualTo("Near");
    }

    @Test
    @DisplayName("updateMe delegates to service")
    void updateMe() {
        PerformerService service = mock(PerformerService.class);
        PerformerMeDto dto = new PerformerMeDto(1L, 1L, "a@test.dev", "PERFORMER", "Updated", "GROUP",
                6, 10, "Madurai", null, null, java.util.List.of(), "bio", "phone", "img", true);
        when(service.updateMe(any(), any())).thenReturn(dto);
        PerformerController controller = new PerformerController(service);
        ResponseEntity<PerformerMeDto> res = controller.updateMe(
                new UserPrincipal(1L, "a@test.dev", "hash", "PERFORMER", true),
                new PerformerUpdateRequest("Updated", "GROUP", 6, 10, "Madurai",
                        java.math.BigDecimal.valueOf(9.9252), java.math.BigDecimal.valueOf(78.1198),
                        "bio", "phone", "img", java.util.Set.of()));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().type()).isEqualTo("GROUP");
    }

    @Test
    @DisplayName("getPerformer omits phone unless organizer")
    void getPerformer() {
        PerformerService service = mock(PerformerService.class);
        PerformerDto dto = new PerformerDto(1L, "Near", "INDIVIDUAL", 3, 5, "Trichy", null, null,
                java.util.List.of(), "bio", "img", true, null);
        when(service.getPerformer(1L, false)).thenReturn(dto);
        PerformerController controller = new PerformerController(service);
        ResponseEntity<PerformerDto> res = controller.getPerformer(1L);
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().phone()).isNull();
    }
}
