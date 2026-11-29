package com.svi.solitaire.model;

import java.util.Objects;

import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;

/**
 * One playing card with a suit, a rank, and a face-up or face-down side.
 *
 * @author Farhiya Ayyub
 */
public final class Card {
    private final Suit suit;
    private final Rank rank;
    // Final: turning a card over makes a new card, so no class can flip one on the board.
    private final boolean faceUp;

    public Card(Suit suit, Rank rank) {
        this(suit, rank, false);
    }

    private Card(Suit suit, Rank rank, boolean faceUp) {
        this.suit = Objects.requireNonNull(suit);
        this.rank = Objects.requireNonNull(rank);
        this.faceUp = faceUp;
    }

    public Suit getSuit() {
        return suit;
    }

    public Rank getRank() {
        return rank;
    }

    public boolean isFaceUp() {
        return faceUp;
    }

    public boolean isRed() {
        return suit.isRed();
    }

    public Card faceUp() {
        return new Card(suit, rank, true);
    }

    public Card faceDown() {
        return new Card(suit, rank, false);
    }

    public String getCode() {
        return suit.getCode() + "-" + rank.getSymbol();
    }

    @Override
    public String toString() {
        if (faceUp) {
            return "[" + getCode() + "]";
        }
        return "[XX]";
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Card card && suit == card.suit && rank == card.rank;
    }

    @Override
    public int hashCode() {
        return Objects.hash(suit, rank);
    }
}
