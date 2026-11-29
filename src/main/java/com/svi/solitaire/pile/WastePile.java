package com.svi.solitaire.pile;

import com.svi.solitaire.model.Card;

/**
 * The waste: the face-up cards drawn from the stock.
 *
 * @author Farhiya Ayyub
 */
public final class WastePile extends CardPile {

    @Override
    public boolean accepts(Card card) {
        return false;
    }

    @Override
    public WastePile copy() {
        return copyCardsInto(new WastePile());
    }

    @Override
    public String getName() {
        return "the waste";
    }
}
