package com.studydeck.dto;

import java.time.LocalDate;
import java.util.List;

public class DeckDetailApiResponse {

    private final Long id;
    private final String title;
    private final String description;
    private final LocalDate examDate;
    private final boolean publicDeck;
    private final List<CardApiResponse> cards;

    public DeckDetailApiResponse(Long id, String title, String description, LocalDate examDate,
                                 boolean publicDeck, List<CardApiResponse> cards) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.examDate = examDate;
        this.publicDeck = publicDeck;
        this.cards = cards;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public boolean isPublicDeck() {
        return publicDeck;
    }

    public List<CardApiResponse> getCards() {
        return cards;
    }
}
