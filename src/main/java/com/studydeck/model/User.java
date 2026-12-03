package com.studydeck.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    private static final int MAX_FAILED_LOGINS = 5;
    private static final Duration LOGIN_LOCK_DURATION = Duration.ofMinutes(15);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private int failedLogins;

    private Instant loginLockedUntil;

    public boolean isLoginLocked(Instant now) {
        return loginLockedUntil != null && loginLockedUntil.isAfter(now);
    }

    public void recordFailedLogin(Instant now) {
        if (isLoginLocked(now)) {
            return;
        }
        if (loginLockedUntil != null) {
            clearFailedLogins();
        }
        failedLogins++;
        if (failedLogins >= MAX_FAILED_LOGINS) {
            loginLockedUntil = now.plus(LOGIN_LOCK_DURATION);
        }
    }

    public void clearFailedLogins() {
        failedLogins = 0;
        loginLockedUntil = null;
    }

    protected User() {
    }

    public User(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
