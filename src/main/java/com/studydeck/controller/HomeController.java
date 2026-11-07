package com.studydeck.controller;

import com.studydeck.service.DeckService;
import com.studydeck.service.ReviewService;
import com.studydeck.service.StarterDeckService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;

@Controller
public class HomeController {

    private final DeckService deckService;
    private final ReviewService reviewService;
    private final StarterDeckService starterDeckService;

    public HomeController(DeckService deckService, ReviewService reviewService, StarterDeckService starterDeckService) {
        this.deckService = deckService;
        this.reviewService = reviewService;
        this.starterDeckService = starterDeckService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("decks", deckService.findAllSummaries());
        model.addAttribute("reviewCount", reviewService.countForToday(LocalDateTime.now()));
        model.addAttribute("starterDecks", starterDeckService.all());
        return "index";
    }
}
