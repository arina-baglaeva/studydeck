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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:deck-api")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DeckApiControllerTest {

    private static final String OWNER = "api-owner@example.com";
    private static final String OTHER = "api-other@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private DeckService deckService;

    @Autowired
    private CardService cardService;

    @Test
    void listsOwnDecksWithCardCounts() throws Exception {
        users.save(new User(OWNER, "unused"));
        Deck deck = deckService.createForUser("Java API", "Термины", null, OWNER);
        cardService.addCard(deck.getId(), "JVM", "машина");
        deckService.setPublicDeck(deck.getId(), true);

        mockMvc.perform(get("/api/decks").with(user(OWNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java API"))
                .andExpect(jsonPath("$[0].cardCount").value(1))
                .andExpect(jsonPath("$[0].publicDeck").value(true));
    }

    @Test
    void returnsDeckWithCards() throws Exception {
        users.save(new User(OWNER, "unused"));
        Deck deck = deckService.createForUser("Java API", null, null, OWNER);
        cardService.addCard(deck.getId(), "JVM", "машина");

        mockMvc.perform(get("/api/decks/" + deck.getId()).with(user(OWNER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(deck.getId()))
                .andExpect(jsonPath("$.cards[0].term").value("JVM"))
                .andExpect(jsonPath("$.cards[0].definition").value("машина"));
    }

    @Test
    void hidesDecksOfOtherUsers() throws Exception {
        users.save(new User(OWNER, "unused"));
        users.save(new User(OTHER, "unused"));
        Deck deck = deckService.createForUser("Личная", null, null, OWNER);

        mockMvc.perform(get("/api/decks/" + deck.getId()).with(user(OTHER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Колода не найдена"));
        mockMvc.perform(get("/api/decks").with(user(OTHER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void requiresAuthenticationAndValidId() throws Exception {
        users.save(new User(OWNER, "unused"));

        mockMvc.perform(get("/api/decks"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
        mockMvc.perform(get("/api/decks/abc").with(user(OWNER)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Колода не найдена"));
    }
}
