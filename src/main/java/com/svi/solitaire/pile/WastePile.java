package com.svi.solitaire.pile;

import java.util.List;

import com.svi.solitaire.model.Card;

/**
 * The waste: the face-up cards drawn from the stock.
 *
 * @author Farhiya Ayyub
 */
public final class WastePile extends CardPile {

    @Override
    public boolean canReceive(List<Card> incoming) {
        return !incoming.isEmpty();
    }

    @Override
    public WastePile copy() {
        return copyCardsInto(new WastePile());
    }

    @Override
    protected void receive(List<Card> incoming) {
        // Cards are drawn one at a time from the top of the stock, so they land in reverse.
        incoming.reversed().forEach(card -> addToTop(card.faceUp()));
    }
}
