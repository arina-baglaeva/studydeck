package com.studydeck.controller;

import com.studydeck.model.User;
import com.studydeck.repository.DeckRepository;
import com.studydeck.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:starter-deck")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StarterDeckControllerTest {

    private static final String COPY_URL = "/decks/starter/java";
    private static final String OWNER = "starter-owner@example.com";
    private static final String OTHER_USER = "starter-other@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private DeckRepository decks;

    @Test
    void homeFormCreatesAnOwnedCopyWithCards() throws Exception {
        users.save(new User(OWNER, "unused"));
        users.save(new User(OTHER_USER, "unused"));

        mockMvc.perform(get("/").with(user(OWNER)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("action=\"" + COPY_URL + "\"")));

        String location = mockMvc.perform(post(COPY_URL).with(user(OWNER)).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();

        assertThat(location).matches("/decks/[0-9]+");
        mockMvc.perform(get(location).with(user(OWNER)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Java: основные термины")))
                .andExpect(content().string(containsString("JVM")))
                .andExpect(content().string(containsString("Карточек: 12")));
        mockMvc.perform(get(location).with(user(OTHER_USER)))
                .andExpect(status().isNotFound());
    }

    @Test
    void copyRequiresAuthenticationAndCsrfToken() throws Exception {
        users.save(new User(OWNER, "unused"));
        long originalCount = decks.count();

        mockMvc.perform(post(COPY_URL).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post(COPY_URL).with(user(OWNER)))
                .andExpect(status().isForbidden());

        assertThat(decks.count()).isEqualTo(originalCount);
    }

    @Test
    void copiesItEnglishAndOopStarterDecks() throws Exception {
        users.save(new User(OWNER, "unused"));

        mockMvc.perform(post("/decks/starter/it-english").with(user(OWNER)).with(csrf()))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/decks/starter/oop-solid").with(user(OWNER)).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(decks.findAllByOwnerEmailOrderByCreatedAtDesc(OWNER))
                .extracting("title")
                .containsExactlyInAnyOrder("ООП и SOLID", "IT English: базовые слова");
    }

    @Test
    void unknownStarterDeckReturns404() throws Exception {
        users.save(new User(OWNER, "unused"));

        mockMvc.perform(post("/decks/starter/unknown").with(user(OWNER)).with(csrf()))
                .andExpect(status().isNotFound());
    }
}
