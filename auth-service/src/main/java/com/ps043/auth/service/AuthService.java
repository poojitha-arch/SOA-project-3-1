package com.ps043.auth.service;

import com.ps043.auth.dto.AuthResponse;
import com.ps043.auth.dto.LoginRequest;
import com.ps043.auth.dto.RegisterRequest;
import com.ps043.auth.model.User;
import com.ps043.auth.repository.UserRepository;
import com.ps043.auth.util.JwtUtil;

import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    private final SecureRandom random = new SecureRandom();

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }

    // REGISTER USER AND SEND OTP
    public String register(RegisterRequest request) {

        if (userRepository.existsByUsername(
                request.getUsername())) {

            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        if (userRepository.existsByEmail(
                request.getEmail())) {

            throw new IllegalArgumentException(
                    "Email already registered"
            );
        }

        String role =
                request.getRole() == null ||
                request.getRole().isBlank()
                ? "FARMER"
                : request.getRole().toUpperCase();

        // Generate 6 digit OTP
        String otp = String.valueOf(
                100000 + random.nextInt(900000)
        );

        User user = new User(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                role
        );

        user.setEmail(request.getEmail());
        user.setEmailVerified(false);
        user.setOtp(otp);
        user.setOtpExpiry(
                LocalDateTime.now().plusMinutes(5)
        );

        userRepository.save(user);

        // Send OTP to registered email
        try {

            emailService.sendOtpEmail(
                    request.getEmail(),
                    otp
            );

        } catch (MailException e) {

            userRepository.delete(user);

            throw new IllegalStateException(
                    "Unable to send OTP email. Check email configuration."
            );
        }

        return "Registration successful. OTP sent to your email.";
    }

    // VERIFY EMAIL USING OTP
    public String verifyEmail(String email, String otp) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Email not registered"
                        )
                );

        if (user.isEmailVerified()) {

            throw new IllegalArgumentException(
                    "Email is already verified"
            );
        }

        if (user.getOtp() == null ||
                !user.getOtp().equals(otp)) {

            throw new IllegalArgumentException(
                    "Invalid OTP"
            );
        }

        if (user.getOtpExpiry() == null ||
                !user.getOtpExpiry().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "OTP expired. Please register again or request a new OTP."
            );
        }

        user.setEmailVerified(true);
        user.setOtp(null);
        user.setOtpExpiry(null);

        userRepository.save(user);

        return "Email verified successfully. You can now login.";
    }
 // RESEND OTP
    public String resendOtp(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Email not registered"
                        )
                );

        if (user.isEmailVerified()) {

            throw new IllegalArgumentException(
                    "Email is already verified"
            );
        }

        String newOtp = String.valueOf(
                100000 + random.nextInt(900000)
        );

        user.setOtp(newOtp);
        user.setOtpExpiry(
                LocalDateTime.now().plusMinutes(5)
        );

        userRepository.save(user);

        try {

            emailService.sendOtpEmail(email, newOtp);

        } catch (MailException e) {

            throw new IllegalStateException(
                    "Unable to resend OTP email. Check email configuration."
            );
        }

        return "New OTP sent successfully";
    }
    // LOGIN USER
    public AuthResponse login(LoginRequest request) {

        User user = userRepository
                .findByUsername(request.getUsername())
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

        if (!user.isEmailVerified()) {

            throw new IllegalArgumentException(
                    "Please verify your email before login"
            );
        }

        String token = jwtUtil.generateToken(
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