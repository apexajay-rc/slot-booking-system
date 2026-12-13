package com.example.slotbooking.auth;

import com.example.slotbooking.common.ApiException;
import com.example.slotbooking.user.*;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Locale;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder; private final AuthenticationManager authenticationManager; private final JwtService jwt; private final long expirationMs;
    public AuthService(UserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager, JwtService jwt, @Value("${app.jwt.expiration-ms}") long expirationMs) { this.users=users; this.encoder=encoder; this.authenticationManager=authenticationManager; this.jwt=jwt; this.expirationMs=expirationMs; }
    @Transactional public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) throw ApiException.conflict("An account with this email already exists");
        AppUser saved = users.save(new AppUser(request.fullName().trim(), email, encoder.encode(request.password()), Role.USER));
        return response(saved);
    }
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(Locale.ROOT), request.password()));
        AppUser user = users.findByEmailIgnoreCase(request.email().trim()).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return response(user);
    }
    private AuthDtos.AuthResponse response(AppUser user) {
        CurrentUser principal = new CurrentUser(user.getId(), user.getEmail(), user.getPasswordHash(), user.getRole());
        return new AuthDtos.AuthResponse(jwt.generateToken(principal), "Bearer", expirationMs / 1000, user.getId(), user.getFullName(), user.getEmail(), user.getRole().name());
    }
}
