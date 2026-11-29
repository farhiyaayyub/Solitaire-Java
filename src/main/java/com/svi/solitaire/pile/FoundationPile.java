package com.svi.solitaire.pile;

import java.util.Locale;
import java.util.Objects;

import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.model.Card;

/**
 * One of the four foundation piles. It accepts only the next card of its suit, from Ace up to
 * King.
 *
 * @author Farhiya Ayyub
 */
public final class FoundationPile extends CardPile {
    private final Suit suit;

    /**
     * Creates an empty foundation.
     *
     * @param suit the only suit this foundation accepts
     * @throws NullPointerException if the suit is null
     */
    public FoundationPile(Suit suit) {
        this.suit = Objects.requireNonNull(suit);
    }

    /**
     * Accepts only a face-up card of this suit that is exactly one rank higher than the top
     * card: an Ace on an empty foundation, then 2, 3, and so on up to the King.
     *
     * @param card the card to check
     * @return true if the card may be placed here
     */
    @Override
    public boolean accepts(Card card) {
        return card != null && card.isFaceUp() && card.getSuit() == suit
                && card.getRank().getValue() == size() + 1;
    }

    /**
     * Returns a new foundation of the same suit with the same cards.
     *
     * @return the copy
     */
    @Override
    public FoundationPile copy() {
        return copyCardsInto(new FoundationPile(suit));
    }

    /**
     * Returns the foundation's name for move sentences.
     *
     * @return a name such as "the clubs foundation"
     */
    @Override
    public String getName() {
        return "the " + suit.name().toLowerCase(Locale.ROOT) + " foundation";
    }
}
