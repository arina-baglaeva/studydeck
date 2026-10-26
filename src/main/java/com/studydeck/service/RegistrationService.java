package com.studydeck.service;

import com.studydeck.model.User;
import com.studydeck.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public RegistrationService(UserRepository userRepository) {
        this.userRepository = userRepository;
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
