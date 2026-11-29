package com.svi.solitaire.model;

import java.util.Objects;

import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;

/**
 * One playing card with a suit, a rank, and a face-up or face-down side. A card never changes:
 * turning it over gives a new card, so no outside class can flip a card that lies on the board.
 *
 * @author Farhiya Ayyub
 */
public final class Card {
    private final Suit suit;
    private final Rank rank;
    private final boolean faceUp;

    /**
     * Creates a face-down card.
     *
     * @param suit the card's suit
     * @param rank the card's rank
     * @throws NullPointerException if the suit or the rank is null
     */
    public Card(Suit suit, Rank rank) {
        this(suit, rank, false);
    }

    private Card(Suit suit, Rank rank, boolean faceUp) {
        this.suit = Objects.requireNonNull(suit);
        this.rank = Objects.requireNonNull(rank);
        this.faceUp = faceUp;
    }

    /**
     * Returns the card's suit.
     *
     * @return the suit
     */
    public Suit getSuit() {
        return suit;
    }

    /**
     * Returns the card's rank.
     *
     * @return the rank
     */
    public Rank getRank() {
        return rank;
    }

    /**
     * Tells whether the player can see the card.
     *
     * @return true if the card is face up
     */
    public boolean isFaceUp() {
        return faceUp;
    }

    /**
     * Tells the card's color.
     *
     * @return true for a Heart or a Diamond
     */
    public boolean isRed() {
        return suit.isRed();
    }

    /**
     * Returns this card turned face up.
     *
     * @return a face-up card of the same suit and rank
     */
    public Card faceUp() {
        return new Card(suit, rank, true);
    }

    /**
     * Returns this card turned face down.
     *
     * @return a face-down card of the same suit and rank
     */
    public Card faceDown() {
        return new Card(suit, rank, false);
    }

    /**
     * Returns the card's code as used in card files.
     *
     * @return a code such as H-A or S-10
     */
    public String getCode() {
        return suit.getCode() + "-" + rank.getSymbol();
    }

    /**
     * Returns how the card is shown on the board.
     *
     * @return the code in brackets, such as [H-A], when face up, or [XX] when face down
     */
    @Override
    public String toString() {
        if (faceUp) {
            return "[" + getCode() + "]";
        }
        return "[XX]";
    }

    /**
     * Compares suit and rank only; whether the card is face up does not matter.
     *
     * @param other the object to compare with
     * @return true if the other object is a card with the same suit and rank
     */
    @Override
    public boolean equals(Object other) {
        return other instanceof Card card && suit == card.suit && rank == card.rank;
    }

    /**
     * Returns a hash from the suit and the rank, so equal cards have the same hash.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(suit, rank);
    }
}
