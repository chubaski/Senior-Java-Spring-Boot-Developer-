package com.example.sample.config;

import com.example.sample.user.User;
import com.example.sample.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppDataInitializer {

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User(null, "admin", passwordEncoder.encode("admin123"), "ROLE_ADMIN,ROLE_USER"));
                userRepository.save(new User(null, "user", passwordEncoder.encode("user123"), "ROLE_USER"));
            }
        };
    }
}
