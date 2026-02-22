package com.kshitij.auth.controller;

import com.kshitij.auth.dto.request.LoginRequest;
import com.kshitij.auth.dto.request.RegisterRequest;
import com.kshitij.auth.dto.response.AuthResponse;
import com.kshitij.auth.dto.response.RegisterResponse;
import com.kshitij.auth.service.AuthService;
import com.kshitij.auth.util.TokenBlacklist;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * All auth endpoints under /auth to avoid collision with business routes.
 *
 * POST /auth/register  — create account
 * POST /auth/login     — get JWT
 * POST /auth/logout    — blacklist token
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenBlacklist tokenBlacklist;

    public AuthController(AuthService authService, TokenBlacklist tokenBlacklist) {
        this.authService = authService;
        this.tokenBlacklist = tokenBlacklist;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            tokenBlacklist.blacklist(authHeader.substring(7));
        }
        return ResponseEntity.ok("Logged out successfully");
    }
}
