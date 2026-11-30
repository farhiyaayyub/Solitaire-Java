package com.svi.solitaire.pile;

import java.util.List;
import java.util.Objects;

import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.model.Card;

/**
 * One of the four foundation piles, built from Ace to King in one suit.
 *
 * @author Farhiya Ayyub
 */
public final class FoundationPile extends CardPile {
    private final Suit suit;

    public FoundationPile(Suit suit) {
        this.suit = Objects.requireNonNull(suit);
    }

    @Override
    public boolean canReceive(List<Card> incoming) {
        if (incoming.size() != 1) {
            return false;
        }
        Card card = incoming.getFirst();
        return card.isFaceUp() && card.getSuit() == suit
                && card.getRank().getValue() == size() + 1;
    }

    @Override
    public FoundationPile copy() {
        return copyCardsInto(new FoundationPile(suit));
    }
}
