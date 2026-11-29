package com.svi.solitaire.shuffle;

import java.util.List;

import com.svi.solitaire.model.Card;

/**
 * The interface for every way of shuffling, so the program can shuffle without knowing which
 * shuffle is used.
 *
 * @author Farhiya Ayyub
 */
public interface ShuffleStrategyIfc {
    List<Card> shuffle(List<Card> cards);

    String getName();
}
