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
    /**
     * Shuffles the cards without changing the given list.
     *
     * @param cards the cards in their current order, next card to draw first
     * @return a new list in shuffled order
     */
    List<Card> shuffle(List<Card> cards);

    String getName();
}
