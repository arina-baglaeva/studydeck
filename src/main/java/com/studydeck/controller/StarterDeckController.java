package com.studydeck.controller;

import com.studydeck.model.Deck;
import com.studydeck.service.JavaStarterDeckService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
public class StarterDeckController {

    private final JavaStarterDeckService javaStarterDeckService;

    public StarterDeckController(JavaStarterDeckService javaStarterDeckService) {
        this.javaStarterDeckService = javaStarterDeckService;
    }

    @PostMapping("/decks/starter/java")
    public String copyJavaDeck(Principal principal) {
        Deck deck = javaStarterDeckService.createCopy(principal.getName());
        return "redirect:/decks/" + deck.getId();
    }
}
