package com.studydeck.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "decks")
public class Deck {

    public static final int TITLE_MAX_LENGTH = 100;
    public static final int DESCRIPTION_MAX_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = TITLE_MAX_LENGTH)
    private String title;

    @Column(length = DESCRIPTION_MAX_LENGTH)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("false")
    private boolean publicDeck;

    @Column
    private Long bestMatchTimeMillis;

    @Column
    private LocalDate examDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @OneToMany(mappedBy = "deck", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Card> cards = new ArrayList<>();

    protected Deck() {
    }

    public Deck(String title, String description) {
        this(title, description, null);
    }

    public Deck(String title, String description, User owner) {
        this.title = title;
        this.description = description;
        this.owner = owner;
    }

    public User getOwner() {
        return owner;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void addCard(Card card) {
        cards.add(card);
        card.setDeck(this);
    }

    public void removeCard(Card card) {
        cards.remove(card);
        card.setDeck(null);
    }

    public boolean recordMatchTime(long timeMillis) {
        if (bestMatchTimeMillis != null && bestMatchTimeMillis <= timeMillis) {
            return false;
        }
        bestMatchTimeMillis = timeMillis;
        return true;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getBestMatchTimeMillis() {
        return bestMatchTimeMillis;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public boolean isPublicDeck() {
        return publicDeck;
    }

    public void setPublicDeck(boolean publicDeck) {
        this.publicDeck = publicDeck;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public List<Card> getCards() {
        return cards;
    }
}
