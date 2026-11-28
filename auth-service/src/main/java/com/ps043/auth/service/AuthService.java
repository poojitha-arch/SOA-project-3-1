package com.ps043.auth.service;

import com.ps043.auth.dto.AuthResponse;
import com.ps043.auth.dto.LoginRequest;
import com.ps043.auth.dto.RegisterRequest;

import com.ps043.auth.model.User;
import com.ps043.auth.repository.UserRepository;
import com.ps043.auth.util.JwtUtil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtUtil jwtUtil;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public String register(RegisterRequest request) {

        if (userRepository.existsByUsername(
                request.getUsername())) {

            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        String role =
                request.getRole() == null ||
                request.getRole().isBlank()
                ? "FARMER"
                : request.getRole().toUpperCase();

        User user = new User(
                request.getUsername(),

                passwordEncoder.encode(
                        request.getPassword()
                ),

                role
        );

        userRepository.save(user);

        return "User registered successfully";
    }

    public AuthResponse login(
            LoginRequest request) {

        User user =
                userRepository
                    .findByUsername(
                        request.getUsername()
                    )
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                            "Invalid username or password"
                        )
                    );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid username or password"
            );
        }

       String token =
                jwtUtil.generateToken(
                    user.getUsername(),
                    user.getRole()
                );

        return new AuthResponse(
                token,
                user.getUsername(),
                user.getRole()
        );
    }
}