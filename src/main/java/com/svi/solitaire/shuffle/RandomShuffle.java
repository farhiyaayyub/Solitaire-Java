package com.svi.solitaire.shuffle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.svi.solitaire.model.Card;

/**
 * A shuffle that mixes the cards into a random order.
 *
 * @author Farhiya Ayyub
 */
public final class RandomShuffle implements ShuffleStrategyIfc {
    @Override
    public List<Card> shuffle(List<Card> cards) {
        List<Card> result = new ArrayList<>(cards);
        Collections.shuffle(result);
        return List.copyOf(result);
    }

    @Override
    public String getName() {
        return "Random";
    }
}
