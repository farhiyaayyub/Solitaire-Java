package com.svi.solitaire.pile;

import java.util.Locale;
import java.util.Objects;

import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.model.Card;

/**
 * One of the four foundation piles.
 *
 * @author Farhiya Ayyub
 */
public final class FoundationPile extends CardPile {
    private final Suit suit;

    public FoundationPile(Suit suit) {
        this.suit = Objects.requireNonNull(suit);
    }

    @Override
    public boolean accepts(Card card) {
        return card != null && card.isFaceUp() && card.getSuit() == suit
                && card.getRank().getValue() == size() + 1;
    }

    @Override
    public FoundationPile copy() {
        return copyCardsInto(new FoundationPile(suit));
    }

    @Override
    public String getName() {
        return "the " + suit.name().toLowerCase(Locale.ROOT) + " foundation";
    }
}
