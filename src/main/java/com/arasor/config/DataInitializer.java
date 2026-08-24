package com.arasor.config;

import com.arasor.entity.User;
import com.arasor.repository.UserRepository;
import com.arasor.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initDefaultUsers(UserRepository userRepository, AuthService authService) {
        return args -> {
            upsertUser(userRepository, authService,
                    "Cem Sinan", "cem.sinan@arasor.local",
                    "+90 555 111 22 33", "100200300", "arasor123");

            upsertUser(userRepository, authService,
                    "Test Satıcı", "test.satici@arasor.local",
                    "+90 555 444 55 66", "400500600", "satici123");
        };
    }

    private void upsertUser(UserRepository userRepository, AuthService authService,
                            String name, String email, String phone, String telegramChatId, String rawPassword) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
            if (user != null && (user.getPassword() == null || user.getPassword().isBlank())) {
                user.setPassword(authService.encodePassword(rawPassword));
                userRepository.save(user);
            }
            return;
        }

        User user = User.builder()
                .name(name)
                .email(email)
                .phone(phone)
                .password(authService.encodePassword(rawPassword))
                .telegramChatId(telegramChatId)
                .build();
        userRepository.save(user);
    }
}
