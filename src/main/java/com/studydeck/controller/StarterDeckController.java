package com.studydeck.controller;

import com.studydeck.model.Deck;
import com.studydeck.service.StarterDeckService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
public class StarterDeckController {

    private final StarterDeckService starterDeckService;

    public StarterDeckController(StarterDeckService starterDeckService) {
        this.starterDeckService = starterDeckService;
    }

    @PostMapping("/decks/starter/{id}")
    public String copyStarterDeck(@PathVariable String id, Principal principal) {
        Deck deck = starterDeckService.createCopy(id, principal.getName());
        return "redirect:/decks/" + deck.getId();
    }
}
