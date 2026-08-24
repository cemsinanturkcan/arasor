package com.arasor.service;

import com.arasor.dto.AuthResponse;
import com.arasor.dto.LoginRequest;
import com.arasor.dto.ProfileUpdateRequest;
import com.arasor.dto.RegisterRequest;
import com.arasor.dto.UserResponse;
import com.arasor.entity.User;
import com.arasor.exception.BadRequestException;
import com.arasor.exception.ResourceNotFoundException;
import com.arasor.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final Map<String, Long> tokenStore = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new BadRequestException("Bu e-posta adresi zaten kayıtlı");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .telegramChatId(request.getTelegramChatId())
                .build();

        user = userRepository.save(user);
        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail())
                .orElseThrow(() -> new BadRequestException("E-posta veya şifre hatalı"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("E-posta veya şifre hatalı");
        }

        return buildAuthResponse(user);
    }

    public UserResponse getCurrentUser(String token) {
        Long userId = tokenStore.get(extractToken(token));
        if (userId == null) {
            throw new ResourceNotFoundException("Oturum bulunamadı veya süresi doldu");
        }
        return toUserResponse(userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı")));
    }

    /**
     * Profil guncelleme: ad, telefon ve opsiyonel sifre degisikligi.
     * Sifre degistirilecekse mevcut sifrenin dogrulanmasi zorunludur.
     */
    @Transactional
    public UserResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı"));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setName(request.getFullName().trim());
        }
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);

        boolean wantsPasswordChange = request.getNewPassword() != null && !request.getNewPassword().isBlank();
        if (wantsPasswordChange) {
            if (request.getCurrentPassword() == null || request.getCurrentPassword().isBlank()) {
                throw new BadRequestException("Şifre değiştirmek için mevcut şifrenizi girmelisiniz");
            }
            if (user.getPassword() != null &&
                !passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                throw new BadRequestException("Mevcut şifreniz hatalı");
            }
            if (request.getNewPassword().length() < 6) {
                throw new BadRequestException("Yeni şifre en az 6 karakter olmalı");
            }
            if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
                throw new BadRequestException("Yeni şifre mevcut şifrenizle aynı olamaz");
            }
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        return toUserResponse(userRepository.save(user));
    }

    /**
     * Herkese açık profil: id, isim, katilma tarihi.
     */
    @Transactional(readOnly = true)
    public UserResponse getPublicProfile(Long userId) {
        return toUserResponse(userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı")));
    }

    public void logout(String token) {
        tokenStore.remove(extractToken(token));
    }

    /**
     * Authorization basligindan kullanici ID'sini cozumler; oturum gecerli degilse null doner.
     */
    public Long getUserId(String authorization) {
        return tokenStore.get(extractToken(authorization));
    }

    public User resolveUser(String authorization) {
        Long userId = getUserId(authorization);
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId).orElse(null);
    }

    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = UUID.randomUUID().toString();
        tokenStore.put(token, user.getId());
        return AuthResponse.builder()
                .token(token)
                .user(toUserResponse(user))
                .build();
    }

    private String extractToken(String header) {
        if (header == null || header.isBlank()) {
            return "";
        }
        if (header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        return header.trim();
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .telegramChatId(user.getTelegramChatId())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
