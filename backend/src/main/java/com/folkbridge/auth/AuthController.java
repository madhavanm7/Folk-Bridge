package com.folkbridge.auth;

import com.folkbridge.auth.dto.AuthResponse;
import com.folkbridge.auth.dto.LoginRequest;
import com.folkbridge.auth.dto.RegisterRequest;
import com.folkbridge.auth.dto.UserDto;
import com.folkbridge.auth.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Public registration and JWT login")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Register a new user", description = "Creates a user (PERFORMER or ORGANIZER) plus an empty profile.")
    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request);
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(authService.toDto(user));
    }

    @Operation(summary = "Log in", description = "Returns a JWT bearer token plus the user's role.")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.authenticate(request);
        return ResponseEntity.ok(response);
    }
}
