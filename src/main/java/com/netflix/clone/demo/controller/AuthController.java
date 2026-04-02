package com.netflix.clone.demo.controller;

import com.netflix.clone.demo.dto.request.EmailRequest;
import com.netflix.clone.demo.dto.request.LoginRequest;
import com.netflix.clone.demo.dto.request.RegisterRequest;
import com.netflix.clone.demo.dto.response.EmailValidationResponse;
import com.netflix.clone.demo.dto.response.LoginResponse;
import com.netflix.clone.demo.dto.response.UserResponse;
import com.netflix.clone.demo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "회원가입, 로그인, 이메일 중복 확인")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "회원가입")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "로그인 (JWT 발급)")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/validate-email")
    @Operation(summary = "이메일 형식·중복 확인")
    public ResponseEntity<EmailValidationResponse> validateEmail(@Valid @RequestBody EmailRequest request) {
        return ResponseEntity.ok(authService.validateEmail(request));
    }

    @GetMapping("/me")
    @Operation(summary = "현재 로그인 사용자 정보")
    public ResponseEntity<UserResponse> me() {
        return ResponseEntity.ok(authService.me());
    }
}
