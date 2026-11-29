package com.svi.solitaire.shuffle;

/**
 * The shuffle choices the player can pick: Random, In-Faro, Out-Faro, or None. A Faro shuffle has
 * a cycle: after that many shuffles a 52-card deck is back in its first order.
 *
 * @author Farhiya Ayyub
 */
public enum ShuffleType {
    RANDOM(new RandomShuffle(), 1),
    IN(new InFaroShuffle(), 52),
    OUT(new OutFaroShuffle(), 8),
    NONE(new NoShuffle(), 1);

    private final ShuffleStrategyIfc strategy;
    private final int cycle;

    ShuffleType(ShuffleStrategyIfc strategy, int cycle) {
        this.strategy = strategy;
        this.cycle = cycle;
    }

    public ShuffleStrategyIfc getStrategy() {
        return strategy;
    }

    public int getCycle() {
        return cycle;
    }

    public boolean isFaro() {
        return this == IN || this == OUT;
    }
}
