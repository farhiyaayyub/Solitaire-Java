package com.svi.solitaire.shuffle;

/**
 * The In-Faro shuffle, which starts the interleaving with the second half of the deck.
 *
 * @author Farhiya Ayyub
 */
public final class InFaroShuffle extends FaroShuffle {
    @Override
    protected boolean startsWithSecondHalf() {
        return true;
    }

    @Override
    public String getName() {
        return "In Faro";
    }
}
