package com.studydeck.controller;

import com.studydeck.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:registration")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Test
    void createsAccountWithBcryptAndRejectsDuplicateEmail() throws Exception {
        String password = "long enough password";
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Создать аккаунт")));

        mockMvc.perform(post("/register")
                        .param("email", " Student@Example.com ")
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/register"))
                .andExpect(flash().attribute("registered", true));

        String hash = users.findByEmail("student@example.com").orElseThrow().getPasswordHash();
        assertThat(new BCryptPasswordEncoder().matches(password, hash)).isTrue();

        mockMvc.perform(post("/register")
                        .param("email", "student@example.com")
                        .param("password", "another long password"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrorCode("registrationForm", "email", "email.duplicate"))
                .andExpect(content().string(not(containsString("another long password"))));

        assertThat(users.findByEmail("student@example.com").orElseThrow().getPasswordHash()).isEqualTo(hash);
    }

    @Test
    void rejectsPasswordBeyondBcryptByteLimit() throws Exception {
        mockMvc.perform(post("/register")
                        .param("email", "other@example.com")
                        .param("password", "я".repeat(37)))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrorCode("registrationForm", "password", "password.tooLong"));

        assertThat(users.findByEmail("other@example.com")).isEmpty();
    }
}
