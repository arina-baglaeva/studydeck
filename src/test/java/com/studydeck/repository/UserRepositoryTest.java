package com.studydeck.repository;

import com.studydeck.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findsSavedUserByEmail() {
        User saved = userRepository.saveAndFlush(new User("student@example.com", "stored-hash"));
        entityManager.clear();

        User found = userRepository.findByEmail("student@example.com").orElseThrow();

        assertThat(found.getId()).isEqualTo(saved.getId());
        assertThat(found.getPasswordHash()).isEqualTo("stored-hash");
        assertThat(userRepository.findByEmail("absent@example.com")).isEmpty();
    }

    @Test
    void rejectsDuplicateEmail() {
        userRepository.saveAndFlush(new User("student@example.com", "first-hash"));

        assertThatThrownBy(() -> userRepository.saveAndFlush(new User("student@example.com", "second-hash")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
