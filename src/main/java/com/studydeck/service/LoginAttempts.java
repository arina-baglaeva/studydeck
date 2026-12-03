package com.studydeck.service;

import com.studydeck.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
public class LoginAttempts {

    private final UserRepository users;

    public LoginAttempts(UserRepository users) {
        this.users = users;
    }

    public static String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public void recordFailure(String email) {
        users.findByEmailForUpdate(normalizeEmail(email))
                .ifPresent(user -> user.recordFailedLogin(Instant.now()));
    }

    @Transactional
    public void recordSuccess(String email) {
        users.findByEmailForUpdate(email).ifPresent(user -> {
            if (!user.isLoginLocked(Instant.now())) {
                user.clearFailedLogins();
            }
        });
    }
}
