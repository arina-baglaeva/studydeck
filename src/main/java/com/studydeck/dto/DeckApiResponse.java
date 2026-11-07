package com.studydeck.dto;

import java.time.LocalDate;

public class DeckApiResponse {

    private final Long id;
    private final String title;
    private final String description;
    private final long cardCount;
    private final LocalDate examDate;
    private final boolean publicDeck;

    public DeckApiResponse(Long id, String title, String description, long cardCount,
                           LocalDate examDate, boolean publicDeck) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.cardCount = cardCount;
        this.examDate = examDate;
        this.publicDeck = publicDeck;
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

    public long getCardCount() {
        return cardCount;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public boolean isPublicDeck() {
        return publicDeck;
    }
}
