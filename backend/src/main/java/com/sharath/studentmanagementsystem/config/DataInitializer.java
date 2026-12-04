package com.sharath.studentmanagementsystem.config;

import com.sharath.studentmanagementsystem.entity.User;
import com.sharath.studentmanagementsystem.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
@Profile("dev & !prod & !production")
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_ROLE = "ROLE_ADMIN";
    private static final int MIN_PASSWORD_BYTES = 11;
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String developmentPassword;

    public DataInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.dev-admin.password:}") String developmentPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.developmentPassword = developmentPassword;
    }

    @Override
    public void run(String... args) {
        if (developmentPassword.isBlank()) {
            logger.info("Development admin password reset skipped; DEV_ADMIN_PASSWORD is not set.");
            return;
        }

        int passwordBytes = developmentPassword.getBytes(StandardCharsets.UTF_8).length;
        if (passwordBytes < MIN_PASSWORD_BYTES || passwordBytes > MAX_PASSWORD_BYTES) {
            throw new IllegalArgumentException(
                    "DEV_ADMIN_PASSWORD must be between 11 and 72 UTF-8 bytes.");
        }

        Optional<User> existingAdmin = userRepository.findByUsername(ADMIN_USERNAME);
        boolean created = existingAdmin.isEmpty();
        User admin = existingAdmin.orElseGet(User::new);
        admin.setUsername(ADMIN_USERNAME);
        admin.setRole(ADMIN_ROLE);
        admin.setPassword(passwordEncoder.encode(developmentPassword));
        userRepository.save(admin);

        logger.info("Development admin account {}: '{}'.",
                created ? "created" : "updated", ADMIN_USERNAME);
    }
}
