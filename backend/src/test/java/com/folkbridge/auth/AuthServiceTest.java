package com.folkbridge.auth;

import com.folkbridge.auth.dto.AuthResponse;
import com.folkbridge.auth.dto.LoginRequest;
import com.folkbridge.auth.dto.RegisterRequest;
import com.folkbridge.auth.entity.User;
import com.folkbridge.auth.repository.UserRepository;
import com.folkbridge.common.exception.EmailAlreadyExistsException;
import com.folkbridge.organizer.repository.OrganizerRepository;
import com.folkbridge.performer.repository.PerformerRepository;
import com.folkbridge.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AuthService} with mocked repositories.
 */
class AuthServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PerformerRepository performerRepository = mock(PerformerRepository.class);
    private final OrganizerRepository organizerRepository = mock(OrganizerRepository.class);
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtService jwtService = new JwtService(
            "test-secret-key-that-is-long-enough-32!", 3600000);

    private final AuthService service = new AuthService(
            userRepository, performerRepository, organizerRepository, passwordEncoder, jwtService);

    @BeforeEach
    void setUp() {
        // save() returns the passed-in entity (like a real repository)
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(performerRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(organizerRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private User existingUser(String email, User.Role role, String hash) {
        User u = new User(email, hash, role);
        u.setId(1L);
        u.setEnabled(true);
        return u;
    }

    @Test
    @DisplayName("registration creates a hashed user and an empty performer profile")
    void registerPerformer() {
        when(userRepository.existsByEmail("a@test.dev")).thenReturn(false);
        RegisterRequest req = new RegisterRequest("a@test.dev", "password123", "PERFORMER");
        User user = service.register(req);
        assertThat(user.getEmail()).isEqualTo("a@test.dev");
        assertThat(user.getRole()).isEqualTo(User.Role.PERFORMER);
        assertThat(user.getPasswordHash()).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", user.getPasswordHash())).isTrue();
        verify(performerRepository).save(any());
    }

    @Test
    @DisplayName("registration creates an empty organizer profile")
    void registerOrganizer() {
        when(userRepository.existsByEmail("o@test.dev")).thenReturn(false);
        RegisterRequest req = new RegisterRequest("o@test.dev", "password123", "ORGANIZER");
        User user = service.register(req);
        assertThat(user.getRole()).isEqualTo(User.Role.ORGANIZER);
        verify(organizerRepository).save(any());
    }

    @Test
    @DisplayName("duplicate email is rejected")
    void duplicateEmail() {
        when(userRepository.existsByEmail("a@test.dev")).thenReturn(true);
        RegisterRequest req = new RegisterRequest("a@test.dev", "password123", "PERFORMER");
        assertThatThrownBy(() -> service.register(req))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    @DisplayName("invalid role is rejected")
    void invalidRole() {
        when(userRepository.existsByEmail("a@test.dev")).thenReturn(false);
        RegisterRequest req = new RegisterRequest("a@test.dev", "password123", "BOGUS");
        assertThatThrownBy(() -> service.register(req)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("admin cannot self-register")
    void adminCannotRegister() {
        when(userRepository.existsByEmail("a@test.dev")).thenReturn(false);
        RegisterRequest req = new RegisterRequest("a@test.dev", "password123", "ADMIN");
        assertThatThrownBy(() -> service.register(req)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("login succeeds and returns a token")
    void loginSuccess() {
        String hash = passwordEncoder.encode("password123");
        User user = existingUser("a@test.dev", User.Role.PERFORMER, hash);
        when(userRepository.findByEmail("a@test.dev")).thenReturn(Optional.of(user));
        LoginRequest req = new LoginRequest("a@test.dev", "password123");
        AuthResponse res = service.authenticate(req);
        assertThat(res.token()).isNotBlank();
        assertThat(res.role()).isEqualTo("PERFORMER");
        assertThat(res.email()).isEqualTo("a@test.dev");
    }

    @Test
    @DisplayName("wrong password is rejected")
    void wrongPassword() {
        String hash = passwordEncoder.encode("password123");
        User user = existingUser("a@test.dev", User.Role.PERFORMER, hash);
        when(userRepository.findByEmail("a@test.dev")).thenReturn(Optional.of(user));
        LoginRequest req = new LoginRequest("a@test.dev", "wrong");
        assertThatThrownBy(() -> service.authenticate(req))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("unknown email is rejected")
    void unknownEmail() {
        when(userRepository.findByEmail("a@test.dev")).thenReturn(Optional.empty());
        LoginRequest req = new LoginRequest("a@test.dev", "password123");
        assertThatThrownBy(() -> service.authenticate(req))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("disabled account is rejected")
    void disabledAccount() {
        String hash = passwordEncoder.encode("password123");
        User user = existingUser("a@test.dev", User.Role.PERFORMER, hash);
        user.setEnabled(false);
        when(userRepository.findByEmail("a@test.dev")).thenReturn(Optional.of(user));
        LoginRequest req = new LoginRequest("a@test.dev", "password123");
        assertThatThrownBy(() -> service.authenticate(req))
                .isInstanceOf(DisabledException.class);
    }
}
