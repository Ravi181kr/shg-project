
package com.shg.shg_api.service;

import com.shg.shg_api.entity.AppUser;
import com.shg.shg_api.repository.AppUserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSetupService {

    @Bean
    public CommandLineRunner createInitialAdmin(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:}") String username,
            @Value("${app.admin.password:}") String password) {

        return args -> {

            if (username.isBlank() || password.isBlank()) {
                throw new IllegalStateException(
                        "Initial admin credentials are not configured.");
            }

            if (password.length() < 12) {
                throw new IllegalStateException(
                        "Admin password must contain at least 12 characters.");
            }

            if (!userRepository.existsByUsername(username.trim())) {

                AppUser admin = new AppUser();

                admin.setUsername(username.trim());
                admin.setPasswordHash(
                        passwordEncoder.encode(password));
                admin.setRole("ADMIN");
                admin.setEnabled(true);

                userRepository.save(admin);

                System.out.println(
                        "Initial administrator account created successfully.");
            } else {
                System.out.println(
                        "Administrator account already exists. No changes made.");
            }
        };
    }
}
