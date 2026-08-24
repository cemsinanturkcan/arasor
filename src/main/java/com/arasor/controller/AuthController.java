package com.arasor.controller;

import com.arasor.dto.AuthResponse;
import com.arasor.dto.LoginRequest;
import com.arasor.dto.ProfileUpdateRequest;
import com.arasor.dto.RegisterRequest;
import com.arasor.dto.UserResponse;
import com.arasor.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return ResponseEntity.ok(authService.getCurrentUser(authorization));
    }

    /**
     * Profil guncelleme: ad/telefon ve opsiyonel sifre degisikligi.
     */
    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        Long currentUserId = authService.getUserId(authorization);
        return ResponseEntity.ok(authService.updateProfile(currentUserId, request));
    }

    /**
     * Herkese açık profil bilgisi (isim + katilma tarihi).
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<UserResponse> getPublicProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(authService.getPublicProfile(userId));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.logout(authorization);
        return ResponseEntity.noContent().build();
    }
}
