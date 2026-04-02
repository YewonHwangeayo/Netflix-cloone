package com.netflix.clone.demo.service;

import com.netflix.clone.demo.dto.request.EmailRequest;
import com.netflix.clone.demo.dto.request.LoginRequest;
import com.netflix.clone.demo.dto.request.RegisterRequest;
import com.netflix.clone.demo.dto.response.EmailValidationResponse;
import com.netflix.clone.demo.dto.response.LoginResponse;
import com.netflix.clone.demo.dto.response.UserResponse;
import com.netflix.clone.demo.entity.User;
import com.netflix.clone.demo.enums.Role;
import com.netflix.clone.demo.repository.UserRepository;
import com.netflix.clone.demo.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public UserResponse register(RegisterRequest req) {
        String email = normalizeEmail(req.getEmail());
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName().trim());
        user.setRole(Role.USER);
        user.setActive(true);
        user = userRepository.save(user);
        return toResponse(user);
    }

    public LoginResponse login(LoginRequest req) {
        String email = normalizeEmail(req.getEmail());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, req.getPassword()));
        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalArgumentException("Account is disabled");
        }
        String token = jwtService.generateToken(user);
        return new LoginResponse(token, user.getFullName(), user.getEmail(), user.getRole().name());
    }

    public EmailValidationResponse validateEmail(EmailRequest req) {
        String email = normalizeEmail(req.getEmail());
        boolean exists = userRepository.existsByEmail(email);
        return new EmailValidationResponse(true, exists);
    }

    public UserResponse me() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        if (email == null || email.isEmpty()) {
            throw new IllegalStateException("No authenticated user");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
        return toResponse(user);
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private static UserResponse toResponse(User u) {
        return new UserResponse(
                u.getId(),
                u.getEmail(),
                u.getFullName(),
                u.getRole().name(),
                String.valueOf(Boolean.TRUE.equals(u.getActive())),
                u.getCreatedAt(),
                u.getUpdatedAt());
    }
}
