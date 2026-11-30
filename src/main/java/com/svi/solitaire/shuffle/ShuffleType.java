package com.svi.solitaire.shuffle;

/**
 * The shuffle choices the player can pick: Random, In-Faro, Out-Faro, or None.
 *
 * @author Farhiya Ayyub
 */
public enum ShuffleType {
    RANDOM(new RandomShuffle()),
    IN(new InFaroShuffle()),
    OUT(new OutFaroShuffle()),
    NONE(new NoShuffle());

    private final ShuffleStrategyIfc strategy;

    ShuffleType(ShuffleStrategyIfc strategy) {
        this.strategy = strategy;
    }

    public ShuffleStrategyIfc getStrategy() {
        return strategy;
    }

    public boolean isFaro() {
        return this == IN || this == OUT;
    }
}
