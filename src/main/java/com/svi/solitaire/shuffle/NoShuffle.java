package com.svi.solitaire.shuffle;

import java.util.List;

import com.svi.solitaire.model.Card;

/**
 * A shuffle that keeps the cards in the same order.
 *
 * @author Farhiya Ayyub
 */
public final class NoShuffle implements ShuffleStrategyIfc {
    @Override
    public List<Card> shuffle(List<Card> cards) {
        return List.copyOf(cards);
    }

    @Override
    public String getName() {
        return "None";
    }
}
