package com.folkbridge.organizer.controller;

import com.folkbridge.organizer.dto.OrganizerMeDto;
import com.folkbridge.organizer.dto.OrganizerUpdateRequest;
import com.folkbridge.organizer.service.OrganizerService;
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
 * Plain unit test for {@link OrganizerController} (no Spring context).
 */
class OrganizerControllerTest {

    @Test
    @DisplayName("getMe returns own profile")
    void getMe() {
        OrganizerService service = mock(OrganizerService.class);
        OrganizerMeDto dto = new OrganizerMeDto(1L, 1L, "o@test.dev", "ORGANIZER", "Heritage Festivals", "Trichy", "phone");
        when(service.getMe(any())).thenReturn(dto);
        OrganizerController controller = new OrganizerController(service);
        ResponseEntity<OrganizerMeDto> res = controller.getMe(new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().organizationName()).isEqualTo("Heritage Festivals");
    }

    @Test
    @DisplayName("updateMe delegates to service")
    void updateMe() {
        OrganizerService service = mock(OrganizerService.class);
        OrganizerMeDto dto = new OrganizerMeDto(1L, 1L, "o@test.dev", "ORGANIZER", "New Org", "Madurai", "newphone");
        when(service.updateMe(any(), any())).thenReturn(dto);
        OrganizerController controller = new OrganizerController(service);
        ResponseEntity<OrganizerMeDto> res = controller.updateMe(
                new UserPrincipal(1L, "o@test.dev", "hash", "ORGANIZER", true),
                new OrganizerUpdateRequest("New Org", "Madurai", "newphone"));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().district()).isEqualTo("Madurai");
    }
}
