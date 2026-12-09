package com.folkbridge.security;

import com.folkbridge.auth.entity.User;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link JwtService}. Pure logic — no Spring context.
 */
class JwtServiceTest {

    private static final String SECRET = "my-test-secret-key-that-is-long-enough-32!";

    @Test
    @DisplayName("generated token carries id, email and role and validates")
    void generateAndValidate() {
        JwtService jwt = new JwtService(SECRET, 86400000);
        User principal = new User();
        principal.setId(42L);
        principal.setEmail("performer@test.dev");
        principal.setRole(User.Role.PERFORMER);
        principal.setPasswordHash("hash");
        principal.setEnabled(true);

        UserPrincipal up = new UserPrincipal(principal.getId(), principal.getEmail(),
                principal.getPasswordHash(), principal.getRole().name(), principal.isEnabled());
        String token = jwt.generateToken(up);

        assertThat(token).isNotBlank();
        assertThat(jwt.extractEmail(token)).isEqualTo("performer@test.dev");
        assertThat(jwt.extractUserId(token)).isEqualTo(42L);
        assertThat(jwt.extractRole(token)).isEqualTo("PERFORMER");
        assertThat(jwt.isTokenExpired(token)).isFalse();
        assertThat(jwt.validateToken(token, up)).isTrue();
    }

    @Test
    @DisplayName("token is invalid for a different user")
    void invalidForDifferentUser() {
        JwtService jwt = new JwtService(SECRET, 86400000);
        UserPrincipal up = new UserPrincipal(1L, "a@test.dev", "hash", "PERFORMER", true);
        UserPrincipal other = new UserPrincipal(2L, "b@test.dev", "hash", "ORGANIZER", true);
        String token = jwt.generateToken(up);
        assertThat(jwt.validateToken(token, other)).isFalse();
    }

    @Test
    @DisplayName("tampered token is rejected")
    void tamperedTokenRejected() {
        JwtService jwt = new JwtService(SECRET, 86400000);
        UserPrincipal up = new UserPrincipal(1L, "a@test.dev", "hash", "PERFORMER", true);
        jwt.generateToken(up);
        assertThatThrownBy(() -> jwt.validateToken("a.b.c", up))
                .isInstanceOf(JwtException.class);
    }
}
