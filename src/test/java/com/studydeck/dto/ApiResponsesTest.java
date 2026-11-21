package com.studydeck.dto;

import com.studydeck.model.Card;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponsesTest {

    @Test
    void deckApiResponseExposesAllFields() {
        LocalDate examDate = LocalDate.of(2026, 12, 25);
        DeckApiResponse response = new DeckApiResponse(7L, "Java", "Термины", 12, examDate, true);

        assertThat(response.getId()).isEqualTo(7L);
        assertThat(response.getTitle()).isEqualTo("Java");
        assertThat(response.getDescription()).isEqualTo("Термины");
        assertThat(response.getCardCount()).isEqualTo(12);
        assertThat(response.getExamDate()).isEqualTo(examDate);
        assertThat(response.isPublicDeck()).isTrue();
    }

    @Test
    void cardApiResponseMapsSpacedRepetitionState() {
        Card card = new Card("JVM", "виртуальная машина");
        card.setIntervalDays(6);
        card.setRepetitions(3);
        card.setEaseFactor(2.1);
        LocalDateTime nextReviewAt = LocalDateTime.of(2026, 12, 20, 9, 0);
        card.setNextReviewAt(nextReviewAt);

        CardApiResponse response = CardApiResponse.from(card);

        assertThat(response.getTerm()).isEqualTo("JVM");
        assertThat(response.getDefinition()).isEqualTo("виртуальная машина");
        assertThat(response.getIntervalDays()).isEqualTo(6);
        assertThat(response.getRepetitions()).isEqualTo(3);
        assertThat(response.getEaseFactor()).isEqualTo(2.1);
        assertThat(response.getNextReviewAt()).isEqualTo(nextReviewAt);
    }
}
