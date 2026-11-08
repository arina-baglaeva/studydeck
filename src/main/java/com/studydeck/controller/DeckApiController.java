package com.studydeck.controller;

import com.studydeck.dto.CardApiResponse;
import com.studydeck.dto.DeckApiResponse;
import com.studydeck.dto.DeckDetailApiResponse;
import com.studydeck.model.Deck;
import com.studydeck.service.CardService;
import com.studydeck.service.DeckService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/decks")
public class DeckApiController {

    private final DeckService deckService;
    private final CardService cardService;

    public DeckApiController(DeckService deckService, CardService cardService) {
        this.deckService = deckService;
        this.cardService = cardService;
    }

    @GetMapping
    public List<DeckApiResponse> list() {
        return deckService.findApiSummaries();
    }

    @GetMapping("/{id}")
    public DeckDetailApiResponse get(@PathVariable Long id) {
        Deck deck = deckService.getById(id);
        List<CardApiResponse> cards = cardService.findByDeck(id).stream()
                .map(CardApiResponse::from)
                .toList();
        return new DeckDetailApiResponse(deck.getId(), deck.getTitle(), deck.getDescription(),
                deck.getExamDate(), deck.isPublicDeck(), cards);
    }
}
