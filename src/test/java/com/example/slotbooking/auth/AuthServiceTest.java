package com.example.slotbooking.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.slotbooking.common.ApiException;
import com.example.slotbooking.user.AppUser;
import com.example.slotbooking.user.Role;
import com.example.slotbooking.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock private UserRepository users;
    @Mock private PasswordEncoder encoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwt;

    private AuthService service;

    @BeforeEach
    void setUp() {
        service = new AuthService(users, encoder, authenticationManager, jwt, 3_600_000L, "test-manager-invitation-secret");
    }

    private void stubSuccessfulRegistration() {
        when(users.existsByEmailIgnoreCase("person@example.com")).thenReturn(false);
        when(encoder.encode("StrongPass123")).thenReturn("encoded-password");
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwt.generateToken(any())).thenReturn("test-access-token");
    }

    @Test
    void registrationDefaultsToUserWhenRoleIsOmitted() {
        stubSuccessfulRegistration();
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "Test Person", "person@example.com", "StrongPass123", null, null);

        AuthDtos.AuthResponse response = service.register(request);

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(users).save(captor.capture());
        assertEquals(Role.USER, captor.getValue().getRole());
        assertEquals("USER", response.role());
    }

    @Test
    void registrationCreatesManagerWhenInvitationCodeIsCorrect() {
        stubSuccessfulRegistration();
        AuthDtos.RegisterRequest request = new AuthDtos.RegisterRequest(
            "Test Person", "person@example.com", "StrongPass123", Role.MANAGER, "test-manager-invitation-secret");

        AuthDtos.AuthResponse response = service.register(request);

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(users).save(captor.capture());
        assertEquals(Role.MANAGER, captor.getValue().getRole());
        assertEquals("MANAGER", response.role());
    }

    @Test
    void managerRegistrationIsRejectedWhenInvitationCodeIsMissingOrIncorrect() {
        AuthDtos.RegisterRequest missing = new AuthDtos.RegisterRequest(
            "Test Person", "person@example.com", "StrongPass123", Role.MANAGER, null);
        AuthDtos.RegisterRequest incorrect = new AuthDtos.RegisterRequest(
            "Test Person", "person@example.com", "StrongPass123", Role.MANAGER, "wrong-code");

        ApiException missingError = assertThrows(ApiException.class, () -> service.register(missing));
        ApiException incorrectError = assertThrows(ApiException.class, () -> service.register(incorrect));

        assertEquals(HttpStatus.FORBIDDEN, missingError.getStatus());
        assertEquals(HttpStatus.FORBIDDEN, incorrectError.getStatus());
        verify(users, never()).save(any(AppUser.class));
    }
}
