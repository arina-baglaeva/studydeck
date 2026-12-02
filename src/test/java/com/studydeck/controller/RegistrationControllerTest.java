package com.studydeck.controller;

import com.studydeck.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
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

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void createsAccountWithBcryptAndRejectsDuplicateEmail() throws Exception {
        String password = "long enough password";
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Создать аккаунт")));

        mockMvc.perform(post("/register").with(csrf())
                        .param("email", " Student@Example.com ")
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/register"))
                .andExpect(flash().attribute("registered", true));

        String hash = users.findByEmail("student@example.com").orElseThrow().getPasswordHash();
        assertThat(new BCryptPasswordEncoder().matches(password, hash)).isTrue();

        mockMvc.perform(post("/register").with(csrf())
                        .param("email", "student@example.com")
                        .param("password", "another long password"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrorCode("registrationForm", "email", "email.duplicate"))
                .andExpect(content().string(not(containsString("another long password"))));

        assertThat(users.findByEmail("student@example.com").orElseThrow().getPasswordHash()).isEqualTo(hash);
    }

    @Test
    void requiresLoginAndSupportsLogout() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(redirectedUrl("http://localhost/login"));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"_csrf\"")));

        String password = "long enough password";
        mockMvc.perform(post("/register").with(csrf())
                        .param("email", "login@example.com")
                        .param("password", password))
                .andExpect(redirectedUrl("/register"));

        mockMvc.perform(post("/login").with(csrf())
                        .param("email", "login@example.com")
                        .param("password", "incorrect password"))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());

        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/login").with(csrf())
                        .param("email", " Login@Example.com ")
                        .param("password", password))
                .andExpect(authenticated().withUsername("login@example.com"))
                .andReturn().getRequest().getSession(false);

        mockMvc.perform(get("/").session(session))
                .andExpect(status().isOk())
                .andExpect(authenticated());

        mockMvc.perform(post("/logout").session(session))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());
    }

    @Test
    void rejectsRegistrationWithoutCsrfToken() throws Exception {
        mockMvc.perform(post("/register")
                        .param("email", "csrf@example.com")
                        .param("password", "long enough password"))
                .andExpect(status().isForbidden());

        assertThat(users.findByEmail("csrf@example.com")).isEmpty();
    }

    @Test
    void createsDeckForTheAuthenticatedAccount() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("email", "owner@example.com")
                        .param("password", "long enough password"))
                .andExpect(redirectedUrl("/register"));

        Long ownerId = users.findByEmail("owner@example.com").orElseThrow().getId();
        mockMvc.perform(post("/decks").with(csrf()).with(user("owner@example.com"))
                        .param("title", "Моя колода")
                        .param("ownerId", "999"))
                .andExpect(status().is3xxRedirection());

        assertThat(jdbc.queryForObject("select owner_id from decks where title = ?", Long.class, "Моя колода"))
                .isEqualTo(ownerId);
    }

    @Test
    void rejectsPasswordBeyondBcryptByteLimit() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("email", "other@example.com")
                        .param("password", "я".repeat(37)))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrorCode("registrationForm", "password", "password.tooLong"));

        assertThat(users.findByEmail("other@example.com")).isEmpty();
    }
}
