package com.studydeck.controller;

import com.studydeck.model.StudyMode;
import com.studydeck.repository.UserRepository;
import com.studydeck.service.CardService;
import com.studydeck.service.DeckService;
import com.studydeck.service.StudySessionService;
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
import static org.hamcrest.Matchers.allOf;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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

    @Autowired
    private DeckService decks;

    @Autowired
    private CardService cards;

    @Autowired
    private StudySessionService sessions;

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
    void sendsContentSecurityPolicyAndDeniesFraming() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Content-Security-Policy", allOf(
                        containsString("default-src 'self'"),
                        containsString("frame-ancestors 'none'"),
                        containsString("form-action 'self'"),
                        not(containsString("'unsafe-inline'")))));
    }

    @Test
    void locksLoginAfterFiveConsecutiveFailuresAndUnlocksAfterExpiry() throws Exception {
        String email = "lock@example.com";
        String password = "long enough password";
        mockMvc.perform(post("/register").with(csrf())
                        .param("email", email).param("password", password))
                .andExpect(redirectedUrl("/register"));

        for (int attempt = 0; attempt < 4; attempt++) {
            failLogin(email, "wrong password");
        }
        mockMvc.perform(post("/login").with(csrf()).param("email", email).param("password", password))
                .andExpect(authenticated());

        for (int attempt = 0; attempt < 5; attempt++) {
            failLogin(" LOCK@example.com ", "wrong password");
        }
        failLogin(email, password);
        assertThat(jdbc.queryForObject("select failed_logins from users where email = ?", Integer.class, email))
                .isEqualTo(5);

        jdbc.update("update users set login_locked_until = current_timestamp - interval '1' minute where email = ?",
                email);
        mockMvc.perform(post("/login").with(csrf()).param("email", email).param("password", password))
                .andExpect(authenticated());
        assertThat(jdbc.queryForObject("select failed_logins from users where email = ?", Integer.class, email))
                .isZero();
    }

    private void failLogin(String email, String password) throws Exception {
        mockMvc.perform(post("/login").with(csrf()).param("email", email).param("password", password))
                .andExpect(redirectedUrl("/login?error"))
                .andExpect(unauthenticated());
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
    void scopesDeckAccessReviewAndStatisticsToTheOwner() throws Exception {
        String owner = "private-deck@example.com";
        String viewer = "other-user@example.com";
        mockMvc.perform(post("/register").with(csrf())
                        .param("email", owner)
                        .param("password", "long enough password"))
                .andExpect(redirectedUrl("/register"));

        Long deckId = decks.createForUser("Личная колода", null, null, owner).getId();
        Long legacyId = decks.create("Старая колода", null).getId();
        Long cardId = cards.addCard(deckId, "Личный термин", "Личное определение").getId();
        sessions.recordAnswers(deckId, StudyMode.QUIZ, 1, 1);
        String deckUrl = "/decks/" + deckId;

        mockMvc.perform(get("/").with(user(viewer)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Личная колода"))))
                .andExpect(content().string(not(containsString("Старая колода"))));
        mockMvc.perform(get("/decks/" + legacyId).with(user(viewer)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get(deckUrl).with(user(viewer)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get(deckUrl + "/export").with(user(viewer)))
                .andExpect(status().isNotFound());
        mockMvc.perform(post(deckUrl + "/cards/" + cardId + "/delete").with(user(viewer)).with(csrf()))
                .andExpect(status().isNotFound());
        mockMvc.perform(post(deckUrl + "/delete").with(user(viewer)).with(csrf()))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/review/" + cardId + "/answer").with(user(viewer)).with(csrf()))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/review/" + cardId).with(user(viewer)).with(csrf()).param("grade", "GOOD"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/review").with(user(viewer)))
                .andExpect(model().attribute("remaining", 0L));
        mockMvc.perform(get("/stats").with(user(viewer)))
                .andExpect(model().attribute("totalSessions", 0L))
                .andExpect(content().string(not(containsString("Личная колода"))));

        mockMvc.perform(get(deckUrl).with(user(owner)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Личный термин")));
        mockMvc.perform(get("/review").with(user(owner)))
                .andExpect(model().attribute("remaining", 1L));
        mockMvc.perform(get("/stats").with(user(owner)))
                .andExpect(model().attribute("totalSessions", 1L))
                .andExpect(content().string(containsString("Личная колода")));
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
