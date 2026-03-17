package com.ecommerce.spring.kbase.config;

import com.ecommerce.spring.kbase.model.Role;
import com.ecommerce.spring.kbase.model.User;
import com.ecommerce.spring.kbase.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * DataInitializer - Creates test accounts when the application starts
 * This runs automatically after the Spring context is loaded
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        log.info("=== Starting Data Initialization ===");

        // Check if users already exist (to avoid duplicates on restart)
        if (userRepository.count() > 0) {
            log.info("Database already contains users. Skipping initialization.");
            return;
        }

        // Create Admin User
        createUser(
                "admin@kbase.com",
                "admin123",
                "Admin User",
                Role.ADMIN
        );

        // Create Owner User
        createUser(
                "owner@kbase.com",
                "owner123",
                "Owner User",
                Role.OWNER
        );

        // Create Regular User
        createUser(
                "user@kbase.com",
                "user123",
                "Regular User",
                Role.USER
        );

        log.info("=== Data Initialization Completed Successfully ===");
        log.info("Test Accounts Created:");
        log.info("  ADMIN  - Email: admin@kbase.com, Password: admin123");
        log.info("  OWNER  - Email: owner@kbase.com, Password: owner123");
        log.info("  USER   - Email: user@kbase.com,  Password: user123");
        log.info("========================================");
    }

    /**
     * Helper method to create and save a user
     */
    private void createUser(String email, String password, String fullName, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setRole(role);
        user.setActive(true);
        user.setCreatedAt(new Date());

        userRepository.save(user);
        log.info("Created {} user: {}", role, email);
    }
}

