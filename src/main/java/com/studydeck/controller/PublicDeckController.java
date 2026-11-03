package com.studydeck.controller;

import com.studydeck.service.CardService;
import com.studydeck.service.DeckService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
public class PublicDeckController {

    private final DeckService deckService;
    private final CardService cardService;

    public PublicDeckController(DeckService deckService, CardService cardService) {
        this.deckService = deckService;
        this.cardService = cardService;
    }

    @GetMapping("/public")
    public String publicDecks(Model model) {
        model.addAttribute("decks", deckService.findPublicSummaries());
        return "public-decks";
    }

    @GetMapping("/public/{id}")
    public String showPublicDeck(@PathVariable Long id, Model model) {
        model.addAttribute("deck", deckService.getPublicById(id));
        model.addAttribute("deckId", id);
        model.addAttribute("cards", cardService.findPublicDeckCards(id));
        return "public-deck";
    }

    @PostMapping("/public/{id}/copy")
    public String copyPublicDeck(@PathVariable Long id, Principal principal) {
        return "redirect:/decks/" + deckService.copyDeck(id, principal.getName()).getId();
    }
}
