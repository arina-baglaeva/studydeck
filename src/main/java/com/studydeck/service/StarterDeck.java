package com.studydeck.service;

import com.studydeck.dto.ParsedCard;

import java.util.List;

public record StarterDeck(String id, String title, String description, List<ParsedCard> cards) {
}
