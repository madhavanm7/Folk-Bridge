package com.folkbridge.auth;

import com.folkbridge.auth.dto.AuthResponse;
import com.folkbridge.auth.dto.LoginRequest;
import com.folkbridge.auth.dto.RegisterRequest;
import com.folkbridge.auth.dto.UserDto;
import com.folkbridge.auth.entity.User;
import com.folkbridge.auth.repository.UserRepository;
import com.folkbridge.common.exception.EmailAlreadyExistsException;
import com.folkbridge.organizer.entity.Organizer;
import com.folkbridge.organizer.repository.OrganizerRepository;
import com.folkbridge.performer.entity.Performer;
import com.folkbridge.performer.repository.PerformerRepository;
import com.folkbridge.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PerformerRepository performerRepository;
    private final OrganizerRepository organizerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PerformerRepository performerRepository,
                       OrganizerRepository organizerRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.performerRepository = performerRepository;
        this.organizerRepository = organizerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public User register(RegisterRequest request) {
        String roleRaw = request.role().trim().toUpperCase();
        User.Role role;
        try {
            role = User.Role.valueOf(roleRaw);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid role: " + request.role() + ". Allowed: PERFORMER, ORGANIZER");
        }
        if (role == User.Role.ADMIN) {
            throw new IllegalArgumentException("ADMIN role cannot be registered via this endpoint");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Email already registered: " + request.email());
        }

        User user = new User(request.email(), passwordEncoder.encode(request.password()), role);
        user = userRepository.save(user);

        // Create the empty linked profile; the user completes it via /me endpoints.
        if (role == User.Role.PERFORMER) {
            performerRepository.save(new Performer(
                    user, "", Performer.Type.INDIVIDUAL, 1, 0, "",
                    java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO));
        } else {
            organizerRepository.save(new Organizer(user, "", "", ""));
        }

        log.info("Registered user {} with role {}", user.getId(), role);
        return user;
    }

    public AuthResponse authenticate(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!user.isEnabled()) {
            throw new DisabledException("Account is disabled");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        com.folkbridge.security.UserPrincipal principal =
                new com.folkbridge.security.UserPrincipal(
                        user.getId(), user.getEmail(), user.getPasswordHash(),
                        user.getRole().name(), user.isEnabled());
        String token = jwtService.generateToken(principal);
        log.info("User {} logged in", user.getId());
        return new AuthResponse(token, user.getRole().name(), user.getEmail(), user.getId());
    }

    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getEmail(), user.getRole().name());
    }
}
