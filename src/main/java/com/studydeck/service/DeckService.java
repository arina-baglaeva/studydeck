package com.studydeck.service;

import com.studydeck.dto.DeckApiResponse;
import com.studydeck.dto.DeckSummary;
import com.studydeck.dto.MatchResult;
import com.studydeck.dto.ParsedCard;
import com.studydeck.exception.NotFoundException;
import com.studydeck.model.Card;
import com.studydeck.model.Deck;
import com.studydeck.model.User;
import com.studydeck.repository.CardRepository;
import com.studydeck.repository.DeckRepository;
import com.studydeck.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DeckService {

    private final DeckRepository deckRepository;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;

    public DeckService(DeckRepository deckRepository, CardRepository cardRepository, UserRepository userRepository) {
        this.deckRepository = deckRepository;
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Deck> findAll() {
        String email = CurrentAccount.email();
        return email == null ? deckRepository.findAllByOrderByCreatedAtDesc()
                : deckRepository.findAllByOwnerEmailOrderByCreatedAtDesc(email);
    }

    @Transactional(readOnly = true)
    public List<DeckSummary> findAllSummaries() {
        return deckRepository.findAllSummaries(CurrentAccount.email());
    }

    @Transactional(readOnly = true)
    public Deck getById(Long id) {
        String email = CurrentAccount.email();
        return (email == null ? deckRepository.findById(id) : deckRepository.findByIdAndOwnerEmail(id, email))
                .orElseThrow(() -> new NotFoundException("Колода не найдена"));
    }

    @Transactional(readOnly = true)
    public List<DeckSummary> findPublicSummaries() {
        return deckRepository.findPublicSummaries();
    }

    @Transactional(readOnly = true)
    public List<DeckApiResponse> findApiSummaries() {
        return deckRepository.findApiSummaries(CurrentAccount.email());
    }

    @Transactional(readOnly = true)
    public Deck getPublicById(Long id) {
        return deckRepository.findByIdAndPublicDeckTrue(id)
                .orElseThrow(() -> new NotFoundException("Публичная колода не найдена"));
    }

    @Transactional
    public Deck setPublicDeck(Long id, boolean publicDeck) {
        Deck deck = getById(id);
        deck.setPublicDeck(publicDeck);
        return deck;
    }

    @Transactional
    public Deck copyDeck(Long id, String email) {
        Deck source = getPublicById(id);
        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Аккаунт не найден"));
        List<ParsedCard> cards = source.getCards().stream()
                .map(card -> new ParsedCard(card.getTerm(), card.getDefinition()))
                .toList();
        Deck copy = new Deck(source.getTitle(), source.getDescription(), owner);
        copy.setExamDate(source.getExamDate());
        deckRepository.save(copy);
        for (ParsedCard parsedCard : cards) {
            Card card = new Card(parsedCard.getTerm(), parsedCard.getDefinition());
            copy.addCard(card);
            cardRepository.save(card);
        }
        return copy;
    }

    @Transactional
    public Deck create(String title, String description) {
        return create(title, description, null);
    }

    @Transactional
    public Deck create(String title, String description, LocalDate examDate) {
        return saveNewDeck(title, description, examDate, null);
    }

    @Transactional
    public Deck createForUser(String title, String description, LocalDate examDate, String email) {
        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new AccessDeniedException("Аккаунт не найден"));
        return saveNewDeck(title, description, examDate, owner);
    }

    private Deck saveNewDeck(String title, String description, LocalDate examDate, User owner) {
        Deck deck = new Deck(TextUtils.clean(title), TextUtils.cleanOrNull(description), owner);
        deck.setExamDate(examDate);
        return deckRepository.save(deck);
    }

    @Transactional
    public Deck update(Long id, String title, String description) {
        Deck deck = getById(id);
        deck.setTitle(TextUtils.clean(title));
        deck.setDescription(TextUtils.cleanOrNull(description));
        return deck;
    }

    @Transactional
    public MatchResult recordMatchTime(Long id, long timeMillis) {
        Deck deck = getById(id);
        boolean newRecord = deck.recordMatchTime(timeMillis);
        return new MatchResult(deck.getBestMatchTimeMillis(), newRecord);
    }

    @Transactional
    public void delete(Long id) {
        Deck deck = getById(id);
        deckRepository.delete(deck);
    }
}
