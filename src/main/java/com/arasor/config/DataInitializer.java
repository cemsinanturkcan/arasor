package com.arasor.config;

import com.arasor.entity.User;
import com.arasor.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initDefaultUsers(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            User cemSinan = User.builder()
                    .name("Cem Sinan")
                    .email("cem.sinan@arasor.local")
                    .phone("+90 555 111 22 33")
                    .telegramChatId("100200300")
                    .build();

            User testSatici = User.builder()
                    .name("Test Satıcı")
                    .email("test.satici@arasor.local")
                    .phone("+90 555 444 55 66")
                    .telegramChatId("400500600")
                    .build();

            userRepository.save(cemSinan);
            userRepository.save(testSatici);
        };
    }
}
