package com.svi.solitaire.model;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;

/**
 * A deck of exactly 52 different cards, kept in the order they will be drawn.
 *
 * @author Farhiya Ayyub
 */
public final class Deck {
    public static final int CARD_COUNT = Suit.values().length * Rank.values().length;

    private final Deque<Card> cards = new ArrayDeque<>();

    public Deck() {
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.addFirst(new Card(suit, rank));
            }
        }
    }

    public Deck(List<Card> drawOrder) {
        Set<Card> uniqueCards = new HashSet<>();
        for (Card card : drawOrder) {
            if (!uniqueCards.add(card)) {
                throw new IllegalArgumentException("Duplicate card " + card.getCode());
            }
            cards.addLast(card);
        }
        if (cards.size() != CARD_COUNT) {
            throw new IllegalArgumentException(
                    "Expected " + CARD_COUNT + " cards, found " + cards.size());
        }
    }

    public List<Card> getDrawOrder() {
        return List.copyOf(cards);
    }

    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Empty deck");
        }
        return cards.removeFirst();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }
}
