
package com.ramadanlink.ramadanlink.config;

import com.ramadanlink.ramadanlink.user.Role;
import com.ramadanlink.ramadanlink.user.User;
import com.ramadanlink.ramadanlink.user.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    public AdminSeeder(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (adminEmail == null || adminEmail.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {
            System.out.println("Admin seeding skipped: credentials not configured.");
            return;
        }

        if (adminPassword.length() < 12) {
            throw new IllegalStateException(
                    "Admin password must contain at least 12 characters.");
        }

        var existingUser = userRepository.findByEmailIgnoreCase(adminEmail);

        if (existingUser.isPresent()) {
            if (existingUser.get().getRole() != Role.ADMIN) {
                throw new IllegalStateException(
                        "Configured admin email belongs to a non-admin user.");
            }

            System.out.println("Admin account already exists.");
            return;
        }

        User admin = new User(
                "RamadanLink Administrator",
                adminEmail.trim().toLowerCase(),
                passwordEncoder.encode(adminPassword),
                Role.ADMIN
        );

        userRepository.save(admin);

        System.out.println("Admin account created successfully.");
    }
}
