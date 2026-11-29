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

    /**
     * Takes the top card of the stock and puts it face up on the waste.
     *
     * @param waste the waste pile that receives the card
     * @throws IllegalStateException if the stock is empty
     */
    public void drawTo(WastePile waste) {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot draw from an empty stock");
        }
        waste.addToTop(takeTop().faceUp());
    }

    /**
     * Moves every waste card back to the empty stock face down, so the cards are drawn again in the
     * same order.
     *
     * @param waste the waste pile to turn over
     * @throws IllegalStateException if the stock is not empty or the waste is empty
     */
    public void recycle(WastePile waste) {
        if (!isEmpty() || waste.isEmpty()) {
            throw new IllegalStateException("Recycle needs an empty stock and a nonempty waste");
        }
        while (!waste.isEmpty()) {
            addToTop(waste.takeTop().faceDown());
        }
    }
}
