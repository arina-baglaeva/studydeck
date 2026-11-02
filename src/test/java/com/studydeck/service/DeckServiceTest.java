package com.studydeck.service;

import com.studydeck.dto.MatchResult;
import com.studydeck.exception.NotFoundException;
import com.studydeck.model.Card;
import com.studydeck.model.Deck;
import com.studydeck.model.User;
import com.studydeck.repository.CardRepository;
import com.studydeck.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Import(DeckService.class)
class DeckServiceTest {

    @Autowired
    private DeckService deckService;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createCleansExtraSpaces() {
        Deck deck = deckService.create("  Java   основы ", "   ");

        assertThat(deck.getTitle()).isEqualTo("Java основы");
        assertThat(deck.getDescription()).isNull();
    }

    @Test
    void updateChangesTitleAndDescription() {
        Deck deck = deckService.create("Old", null);

        deckService.update(deck.getId(), "New", "Описание");

        Deck updated = deckService.getById(deck.getId());
        assertThat(updated.getTitle()).isEqualTo("New");
        assertThat(updated.getDescription()).isEqualTo("Описание");
    }

    @Test
    void firstMatchTimeBecomesRecord() {
        Deck deck = deckService.create("Java", null);

        MatchResult result = deckService.recordMatchTime(deck.getId(), 42_000);

        assertThat(result.isNewRecord()).isTrue();
        assertThat(result.getBestTimeMillis()).isEqualTo(42_000);
        assertThat(result.getBestTime()).isEqualTo("00:42");
        assertThat(deckService.getById(deck.getId()).getBestMatchTimeMillis()).isEqualTo(42_000);
    }

    @Test
    void slowerMatchTimeKeepsRecord() {
        Deck deck = deckService.create("Java", null);
        deckService.recordMatchTime(deck.getId(), 30_000);

        MatchResult result = deckService.recordMatchTime(deck.getId(), 50_000);

        assertThat(result.isNewRecord()).isFalse();
        assertThat(result.getBestTimeMillis()).isEqualTo(30_000);
    }

    @Test
    void fasterMatchTimeReplacesRecord() {
        Deck deck = deckService.create("Java", null);
        deckService.recordMatchTime(deck.getId(), 30_000);

        MatchResult result = deckService.recordMatchTime(deck.getId(), 25_500);

        assertThat(result.isNewRecord()).isTrue();
        assertThat(result.getBestTime()).isEqualTo("00:25");
    }

    @Test
    void recordMatchTimeForMissingDeckThrowsNotFound() {
        assertThatThrownBy(() -> deckService.recordMatchTime(999L, 10_000))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteRemovesDeck() {
        Deck deck = deckService.create("Temp", null);

        deckService.delete(deck.getId());

        assertThatThrownBy(() -> deckService.getById(deck.getId()))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getByIdThrowsWhenDeckMissing() {
        assertThatThrownBy(() -> deckService.getById(999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void setPublicDeckTogglesVisibility() {
        Deck deck = deckService.create("Java", null);

        deckService.setPublicDeck(deck.getId(), true);

        assertThat(deckService.getById(deck.getId()).isPublicDeck()).isTrue();
        assertThat(deckService.findPublicSummaries()).extracting("id").containsExactly(deck.getId());
    }

    @Test
    void copyPublicDeckCopiesCardsAndAssignsNewOwner() {
        userRepository.save(new User("owner@example.com", "unused"));
        userRepository.save(new User("copier@example.com", "unused"));
        Deck source = deckService.createForUser("Java", "Термины", null, "owner@example.com");
        Card card = new Card("JVM", "виртуальная машина");
        source.addCard(card);
        cardRepository.save(card);
        deckService.setPublicDeck(source.getId(), true);

        Deck copy = deckService.copyDeck(source.getId(), "copier@example.com");

        assertThat(copy.getTitle()).isEqualTo("Java");
        assertThat(copy.getDescription()).isEqualTo("Термины");
        assertThat(copy.isPublicDeck()).isFalse();
        assertThat(copy.getOwner().getEmail()).isEqualTo("copier@example.com");
        List<Card> copiedCards = cardRepository.findByDeckIdOrderByIdAsc(copy.getId());
        assertThat(copiedCards).extracting("term").containsExactly("JVM");
    }

    @Test
    void privateDeckCannotBeCopied() {
        userRepository.save(new User("owner@example.com", "unused"));
        userRepository.save(new User("copier@example.com", "unused"));
        Deck privateDeck = deckService.createForUser("Private", null, null, "owner@example.com");

        assertThatThrownBy(() -> deckService.copyDeck(privateDeck.getId(), "copier@example.com"))
                .isInstanceOf(NotFoundException.class);
    }
}
