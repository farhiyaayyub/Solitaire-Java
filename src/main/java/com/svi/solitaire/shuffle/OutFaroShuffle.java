package com.svi.solitaire.shuffle;

/**
 * The Out-Faro shuffle, which starts the interleaving with the first half of the deck.
 *
 * @author Farhiya Ayyub
 */
public final class OutFaroShuffle extends FaroShuffle {
    @Override
    protected boolean startsWithSecondHalf() {
        return false;
    }

    @Override
    public String getName() {
        return "Out Faro";
    }
}
