package com.bookstore.config;

import com.bookstore.repository.UserRepository;
import com.bookstore.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Runs once on startup to ensure the admin account exists with
 * the correct BCrypt-encoded password.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        String adminEmail = "admin@bookstore.com";

        userRepository.findByEmail(adminEmail).ifPresentOrElse(
            user -> {
                user.setPassword(passwordEncoder.encode("Admin@123"));
                userRepository.update(user);
                log.info("✅ Admin user already exists. Updated password to match 'Admin@123'.");
            },
            () -> {
                User admin = new User();
                admin.setName("Admin User");
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setRole("ADMIN");
                userRepository.save(admin);
                log.info("✅ Admin user created: {}", adminEmail);
            }
        );


    }
}
