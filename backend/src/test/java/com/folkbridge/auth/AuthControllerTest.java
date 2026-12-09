package com.folkbridge.auth;

import com.folkbridge.auth.dto.AuthResponse;
import com.folkbridge.auth.dto.UserDto;
import com.folkbridge.auth.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Plain unit test for {@link AuthController} (no Spring context).
 */
class AuthControllerTest {

    @Test
    @DisplayName("register returns created user dto")
    void register() {
        AuthService service = mock(AuthService.class);
        User user = new User("a@test.dev", "hash", User.Role.PERFORMER);
        user.setId(7L);
        UserDto userDto = new UserDto(7L, "a@test.dev", "PERFORMER");
        when(service.register(new com.folkbridge.auth.dto.RegisterRequest(
                "a@test.dev", "password123", "PERFORMER"))).thenReturn(user);
        when(service.toDto(user)).thenReturn(userDto);
        AuthController controller = new AuthController(service);
        ResponseEntity<UserDto> res = controller.register(
                new com.folkbridge.auth.dto.RegisterRequest("a@test.dev", "password123", "PERFORMER"));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(res.getBody().id()).isEqualTo(7L);
    }

    @Test
    @DisplayName("login returns auth response")
    void login() {
        AuthService service = mock(AuthService.class);
        when(service.authenticate(new com.folkbridge.auth.dto.LoginRequest("a@test.dev", "password123")))
                .thenReturn(new AuthResponse("token", "PERFORMER", "a@test.dev", 7L));
        AuthController controller = new AuthController(service);
        ResponseEntity<AuthResponse> res = controller.login(
                new com.folkbridge.auth.dto.LoginRequest("a@test.dev", "password123"));
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(res.getBody().token()).isEqualTo("token");
    }
}
