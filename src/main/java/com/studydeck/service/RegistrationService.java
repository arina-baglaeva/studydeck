package com.studydeck.service;

import com.studydeck.model.User;
import com.studydeck.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean register(String email, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            return false;
        }

        try {
            userRepository.saveAndFlush(new User(email, passwordEncoder.encode(password)));
            return true;
        } catch (DataIntegrityViolationException exception) {
            if (userRepository.findByEmail(email).isPresent()) {
                return false;
            }
            throw exception;
        }
    }
}
