package com.refnet.controller;

import com.refnet.dto.*;
import com.refnet.model.User;
import com.refnet.service.AuthService;
import com.refnet.service.OtpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

    public AuthController(AuthService authService, OtpService otpService) {
        this.authService = authService;
        this.otpService = otpService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and receive JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/verify-college-email")
    @Operation(summary = "Send OTP (omit otp field) or verify college email (include otp)")
    public ResponseEntity<MessageResponse> verifyCollegeEmail(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody VerifyOtpRequest request) {
        if (request.getOtp() == null || request.getOtp().isBlank()) {
            return ResponseEntity.ok(otpService.sendCollegeEmailOtp(currentUser, request.getEmail()));
        }
        return ResponseEntity.ok(otpService.verifyCollegeEmailOtp(
                currentUser, request.getEmail(), request.getOtp()));
    }

    @PostMapping("/verify-work-email")
    @Operation(summary = "Send OTP (omit otp field) or verify work email (include otp)")
    public ResponseEntity<MessageResponse> verifyWorkEmail(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody VerifyOtpRequest request) {
        if (request.getOtp() == null || request.getOtp().isBlank()) {
            return ResponseEntity.ok(otpService.sendWorkEmailOtp(currentUser, request.getEmail()));
        }
        return ResponseEntity.ok(otpService.verifyWorkEmailOtp(
                currentUser, request.getEmail(), request.getOtp()));
    }
}
