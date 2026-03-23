package com.library.lms.service;

import com.library.lms.entity.Role;
import com.library.lms.entity.User;
import com.library.lms.repository.RoleRepository;
import com.library.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Seeds the database with initial roles and admin user on first startup.
 * Runs automatically after the application context is ready.
 * Safe to run on every startup — checks for existence before inserting.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository  roleRepository;
    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("=== Initializing seed data ===");

        // 1. Create roles if they don't exist
        Role adminRole = createRoleIfNotExists("ROLE_ADMIN");
        Role userRole  = createRoleIfNotExists("ROLE_USER");

        // 2. Create default admin user if not present
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .enabled(true)
                .roles(Set.of(adminRole, userRole))
                .build();
            userRepository.save(admin);
            log.info("Created default admin user (username=admin, password=admin123)");
        }

        // 3. Create a sample regular user
        if (!userRepository.existsByUsername("user1")) {
            User user = User.builder()
                .username("user1")
                .password(passwordEncoder.encode("user123"))
                .enabled(true)
                .roles(Set.of(userRole))
                .build();
            userRepository.save(user);
            log.info("Created sample user (username=user1, password=user123)");
        }

        log.info("=== Seed data initialization complete ===");
    }

    private Role createRoleIfNotExists(String name) {
        return roleRepository.findByName(name).orElseGet(() -> {
            Role role = Role.builder().name(name).build();
            roleRepository.save(role);
            log.info("Created role: {}", name);
            return role;
        });
    }
}
