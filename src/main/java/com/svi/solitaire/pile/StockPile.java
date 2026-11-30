package com.svi.solitaire.pile;

import java.util.List;

import com.svi.solitaire.model.Card;

/**
 * The stock: the face-down cards that have not been drawn yet.
 *
 * @author Farhiya Ayyub
 */
public final class StockPile extends CardPile {

    public StockPile(List<Card> drawOrder) {
        for (Card card : drawOrder.reversed()) {
            addToTop(card.faceDown());
        }
    }

    @Override
    public boolean canReceive(List<Card> incoming) {
        // Only a recycle fills the stock, and only once it is empty.
        return isEmpty() && !incoming.isEmpty();
    }

    @Override
    public StockPile copy() {
        return copyCardsInto(new StockPile(List.of()));
    }

    @Override
    protected void receive(List<Card> incoming) {
        // The waste is turned over as a whole, so its cards are drawn again in the same order.
        incoming.reversed().forEach(card -> addToTop(card.faceDown()));
    }
}
