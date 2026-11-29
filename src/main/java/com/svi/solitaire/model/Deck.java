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
    /** 4 suits x 13 ranks = 52 cards. */
    public static final int CARD_COUNT = Suit.values().length * Rank.values().length;

    private final Deque<Card> cards = new ArrayDeque<>();

    /**
     * Creates all 52 cards, one for each suit and rank. Each new card is added to the front, so
     * the last card created (the King of Spades) is drawn first.
     */
    public Deck() {
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.addFirst(new Card(suit, rank));
            }
        }
    }

    /**
     * Creates a deck from a list of cards, where the first card in the list is drawn first.
     *
     * @param drawOrder the 52 cards, next card to draw first
     * @throws IllegalArgumentException on a duplicate card or if there are not exactly 52
     */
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

    /**
     * Returns the cards in draw order without removing them from the deck.
     *
     * @return an unmodifiable list, next card first
     */
    public List<Card> getDrawOrder() {
        return List.copyOf(cards);
    }

    /**
     * Removes the next card from the deck.
     *
     * @return the card that was on top
     * @throws IllegalStateException if the deck is empty
     */
    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Empty deck");
        }
        return cards.removeFirst();
    }

    /**
     * Tells whether every card has been drawn.
     *
     * @return true if the deck has no cards left
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }
}
