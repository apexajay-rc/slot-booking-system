package com.example.slotbooking.auth;

import com.example.slotbooking.common.ApiException;
import com.example.slotbooking.user.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwt;
    private final long expirationMs;
    private final String managerRegistrationCode;

    public AuthService(
        UserRepository users,
        PasswordEncoder encoder,
        AuthenticationManager authenticationManager,
        JwtService jwt,
        @Value("${app.jwt.expiration-ms}") long expirationMs,
        @Value("${app.registration.manager-code:}") String managerRegistrationCode
    ) {
        this.users = users;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwt = jwt;
        this.expirationMs = expirationMs;
        this.managerRegistrationCode = managerRegistrationCode;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Role requestedRole = request.role() == null ? Role.USER : request.role();

        // A MANAGER role is never granted based on the frontend's role selection alone.
        // The invitation secret is configured only on the backend and compared in constant time.
        if (requestedRole == Role.MANAGER && !hasValidManagerInvitation(request.managerInvitationCode())) {
            throw ApiException.forbidden("A valid manager invitation code is required to register as MANAGER.");
        }

        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }

        AppUser saved = users.save(new AppUser(
            request.fullName().trim(),
            email,
            encoder.encode(request.password()),
            requestedRole
        ));
        return response(saved);
    }

    private boolean hasValidManagerInvitation(String suppliedCode) {
        if (managerRegistrationCode == null || managerRegistrationCode.isBlank()
            || suppliedCode == null || suppliedCode.isBlank()) {
            return false;
        }
        byte[] expected = managerRegistrationCode.getBytes(StandardCharsets.UTF_8);
        byte[] supplied = suppliedCode.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, supplied);
    }

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        AppUser user = users.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return response(user);
    }

    private AuthDtos.AuthResponse response(AppUser user) {
        CurrentUser principal = new CurrentUser(user.getId(), user.getEmail(), user.getPasswordHash(), user.getRole());
        return new AuthDtos.AuthResponse(
            jwt.generateToken(principal),
            "Bearer",
            expirationMs / 1000,
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole().name()
        );
    }
}
