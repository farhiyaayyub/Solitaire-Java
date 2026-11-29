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
    public boolean accepts(Card card) {
        return false;
    }

    @Override
    public StockPile copy() {
        return copyCardsInto(new StockPile(List.of()));
    }

    @Override
    public String getName() {
        return "the stock";
    }

    public void drawTo(WastePile waste) {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot draw from an empty stock");
        }
        waste.addToTop(takeTop().faceUp());
    }

    public void recycle(WastePile waste) {
        if (!isEmpty() || waste.isEmpty()) {
            throw new IllegalStateException("Recycle needs an empty stock and a nonempty waste");
        }
        while (!waste.isEmpty()) {
            addToTop(waste.takeTop().faceDown());
        }
    }
}
