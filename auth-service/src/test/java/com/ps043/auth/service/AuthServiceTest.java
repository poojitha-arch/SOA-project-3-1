package com.ps043.auth.service;




import com.ps043.auth.dto.AuthResponse;
import com.ps043.auth.dto.LoginRequest;
import com.ps043.auth.dto.RegisterRequest;
import com.ps043.auth.model.User;
import com.ps043.auth.repository.UserRepository;
import com.ps043.auth.util.JwtUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequest();
        loginRequest.setUsername("farmer1");
        loginRequest.setPassword("Farmer@123");

        user = new User(
            "farmer1",
            "encodedPassword",
            "FARMER"
        );
    }

    @Test
    void loginSuccess() {
        when(userRepository.findByUsername("farmer1"))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
            "Farmer@123", "encodedPassword"
        )).thenReturn(true);

        when(jwtUtil.generateToken("farmer1", "FARMER"))
            .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(loginRequest);

        assertEquals("test-jwt-token", response.getToken());
        assertEquals("farmer1", response.getUsername());
        assertEquals("FARMER", response.getRole());
    }

    @Test
    void loginWrongPassword() {
        when(userRepository.findByUsername("farmer1"))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
            "wrongPassword", "encodedPassword"
        )).thenReturn(false);

        loginRequest.setPassword("wrongPassword");

        assertThrows(
            IllegalArgumentException.class,
            () -> authService.login(loginRequest)
        );
    }

    @Test
    void loginUserNotFound() {
        when(userRepository.findByUsername("unknown"))
            .thenReturn(Optional.empty());

        loginRequest.setUsername("unknown");

        assertThrows(
            IllegalArgumentException.class,
            () -> authService.login(loginRequest)
        );
    }

    @Test
    void registerDuplicateUsername() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("farmer1");
        request.setPassword("Farmer@123");

        when(userRepository.existsByUsername("farmer1"))
            .thenReturn(true);

        assertThrows(
            IllegalArgumentException.class,
            () -> authService.register(request)
        );

        verify(userRepository, never()).save(any(User.class));
    }
}
