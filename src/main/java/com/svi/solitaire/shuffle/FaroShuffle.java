package com.svi.solitaire.shuffle;

import java.util.ArrayList;
import java.util.List;

import com.svi.solitaire.model.Card;

/**
 * A perfect (Faro) shuffle.
 *
 * @author Farhiya Ayyub
 */
public abstract class FaroShuffle implements ShuffleStrategyIfc {
    protected abstract boolean startsWithSecondHalf();

    @Override
    public List<Card> shuffle(List<Card> cards) {
        if (cards.size() % 2 != 0) {
            throw new IllegalArgumentException("A Faro shuffle requires an even number of cards");
        }
        int half = cards.size() / 2;
        int firstStart = 0;
        int secondStart = half;
        if (startsWithSecondHalf()) {
            firstStart = half;
            secondStart = 0;
        }
        List<Card> result = new ArrayList<>(cards.size());
        for (int index = 0; index < half; index++) {
            result.add(cards.get(firstStart + index));
            result.add(cards.get(secondStart + index));
        }
        return List.copyOf(result);
    }
}
