package com.studydeck.controller;

import com.studydeck.model.Deck;
import com.studydeck.model.User;
import com.studydeck.repository.UserRepository;
import com.studydeck.service.CardService;
import com.studydeck.service.DeckService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:public-deck")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PublicDeckControllerTest {

    private static final String OWNER = "public-owner@example.com";
    private static final String VIEWER = "public-viewer@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private DeckService deckService;

    @Autowired
    private CardService cardService;

    @Test
    void listsPublicDecksAndCopiesThemToTheViewer() throws Exception {
        users.save(new User(OWNER, "unused"));
        users.save(new User(VIEWER, "unused"));
        Deck deck = deckService.createForUser("Публичная Java", "Термины", null, OWNER);
        cardService.addCard(deck.getId(), "JVM", "виртуальная машина");
        deckService.setPublicDeck(deck.getId(), true);

        mockMvc.perform(get("/public").with(user(VIEWER)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Публичная Java")));

        mockMvc.perform(get("/public/" + deck.getId()).with(user(VIEWER)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("JVM")))
                .andExpect(content().string(containsString("Скопировать себе")));

        String location = mockMvc.perform(post("/public/" + deck.getId() + "/copy")
                        .with(user(VIEWER)).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/decks/*"))
                .andReturn().getResponse().getRedirectedUrl();

        assertThat(location).isNotEqualTo("/decks/" + deck.getId());
        mockMvc.perform(get(location).with(user(VIEWER)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Публичная Java")))
                .andExpect(content().string(containsString("JVM")));
        mockMvc.perform(get(location).with(user(OWNER)))
                .andExpect(status().isNotFound());
    }

    @Test
    void privateDeckIsNotListedOrCopyable() throws Exception {
        users.save(new User(OWNER, "unused"));
        users.save(new User(VIEWER, "unused"));
        Deck privateDeck = deckService.createForUser("Секретная колода", null, null, OWNER);

        mockMvc.perform(get("/public").with(user(VIEWER)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Секретная колода"))));
        mockMvc.perform(get("/public/" + privateDeck.getId()).with(user(VIEWER)))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/public/" + privateDeck.getId() + "/copy")
                        .with(user(VIEWER)).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void publicDecksRequireLoginAndCsrf() throws Exception {
        users.save(new User(OWNER, "unused"));
        Deck deck = deckService.createForUser("Публичная", null, null, OWNER);
        deckService.setPublicDeck(deck.getId(), true);

        mockMvc.perform(get("/public"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/public/" + deck.getId() + "/copy").with(user(OWNER)))
                .andExpect(status().isForbidden());
    }
}
