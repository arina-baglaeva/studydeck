package com.studydeck.service;

import com.studydeck.exception.NotFoundException;
import com.studydeck.model.Deck;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StarterDeckService {

    private final DeckService deckService;
    private final CardService cardService;

    public StarterDeckService(DeckService deckService, CardService cardService) {
        this.deckService = deckService;
        this.cardService = cardService;
    }

    public List<StarterDeck> all() {
        return StarterDeckCatalog.all();
    }

    @Transactional
    public Deck createCopy(String id, String email) {
        StarterDeck starter = StarterDeckCatalog.findById(id)
                .orElseThrow(() -> new NotFoundException("Готовый набор не найден"));
        Deck deck = deckService.createForUser(starter.title(), starter.description(), null, email);
        cardService.addCards(deck.getId(), starter.cards());
        return deck;
    }
}
