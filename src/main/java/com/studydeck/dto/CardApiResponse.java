package com.studydeck.dto;

import com.studydeck.model.Card;

import java.time.LocalDateTime;

public class CardApiResponse {

    private final Long id;
    private final String term;
    private final String definition;
    private final int intervalDays;
    private final int repetitions;
    private final double easeFactor;
    private final LocalDateTime nextReviewAt;

    public CardApiResponse(Long id, String term, String definition, int intervalDays,
                           int repetitions, double easeFactor, LocalDateTime nextReviewAt) {
        this.id = id;
        this.term = term;
        this.definition = definition;
        this.intervalDays = intervalDays;
        this.repetitions = repetitions;
        this.easeFactor = easeFactor;
        this.nextReviewAt = nextReviewAt;
    }

    public static CardApiResponse from(Card card) {
        return new CardApiResponse(card.getId(), card.getTerm(), card.getDefinition(),
                card.getIntervalDays(), card.getRepetitions(), card.getEaseFactor(), card.getNextReviewAt());
    }

    public Long getId() {
        return id;
    }

    public String getTerm() {
        return term;
    }

    public String getDefinition() {
        return definition;
    }

    public int getIntervalDays() {
        return intervalDays;
    }

    public int getRepetitions() {
        return repetitions;
    }

    public double getEaseFactor() {
        return easeFactor;
    }

    public LocalDateTime getNextReviewAt() {
        return nextReviewAt;
    }
}
