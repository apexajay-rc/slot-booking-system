package com.example.slotbooking.config;

import com.example.slotbooking.user.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ManagerBootstrap {
    @Bean CommandLineRunner createInitialManager(UserRepository users, PasswordEncoder encoder,
        @Value("${app.bootstrap.manager-email:}") String email,
        @Value("${app.bootstrap.manager-password:}") String password,
        @Value("${app.bootstrap.manager-name:Default Manager}") String name) {
        return args -> {
            if (email != null && !email.isBlank() && password != null && !password.isBlank()) {
                String normalized = email.trim().toLowerCase();
                if (!users.existsByEmailIgnoreCase(normalized)) users.save(new AppUser(name, normalized, encoder.encode(password), Role.MANAGER));
            }
        };
    }
}
