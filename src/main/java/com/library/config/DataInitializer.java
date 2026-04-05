package com.library.config;

import com.library.entity.User;
import com.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.defaults.librarian.username}")
    private String librarianUsername;

    @Value("${app.defaults.librarian.password}")
    private String librarianPassword;

    @Value("${app.defaults.client.username}")
    private String clientUsername;

    @Value("${app.defaults.client.password}")
    private String clientPassword;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {

            if (librarianUsername.isBlank() || librarianPassword.isBlank()
                || clientUsername.isBlank() || clientPassword.isBlank()) {
                log.warn("Skipping default user creation: APP_DEFAULT_* environment variables are not set.");
                return;
            }

            log.info("Initializing default users in the unified User table...");

            // 1. Create Librarian
            User librarian = User.builder()
                    .name("System Librarian")
                    .username(librarianUsername)
                    .password(passwordEncoder.encode(librarianPassword))
                    .role("ROLE_LIBRARIAN")
                    .build();
            userRepository.save(librarian);

            // 2. Create Initial Client (now just another User record)
            User alice = User.builder()
                    .name("Alice Smith")
                    .username(clientUsername)
                    .password(passwordEncoder.encode(clientPassword))
                    .role("ROLE_CLIENT")
                    .build();
            userRepository.save(alice);

            log.info("Unified users initialized: {}, {}", librarianUsername, clientUsername);
        }
    }
}
