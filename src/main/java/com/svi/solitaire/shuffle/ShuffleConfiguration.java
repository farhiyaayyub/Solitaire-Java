package com.svi.solitaire.shuffle;

import java.util.List;
import java.util.Objects;

import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;

/**
 * The player's shuffle settings: the shuffle, how many times to apply it, and whether to mix the
 * deck randomly first.
 *
 * @param type the shuffle to apply
 * @param times how many times to apply it; more than 1 only for a Faro shuffle
 * @param randomStart true to mix the deck randomly before a Faro shuffle
 * @author Farhiya Ayyub
 */
public record ShuffleConfiguration(ShuffleType type, int times, boolean randomStart) {
    public static final ShuffleConfiguration RANDOM =
            new ShuffleConfiguration(ShuffleType.RANDOM, 1, false);

    /**
     * Checks the settings.
     *
     * @throws IllegalArgumentException if times is outside 1 to the shuffle's cycle, or a
     *         random start is set for a shuffle that is not a Faro shuffle
     */
    public ShuffleConfiguration {
        Objects.requireNonNull(type, "type");
        if (times < 1 || times > type.getCycle()) {
            throw new IllegalArgumentException(
                    "Shuffle count must be from 1 to " + type.getCycle());
        }
        if (randomStart && !type.isFaro()) {
            throw new IllegalArgumentException("Only Faro shuffles start from a randomized deck");
        }
    }

    public Deck prepareDeck() {
        return prepareDeck(new Deck());
    }

    /**
     * Mixes the deck randomly first if the settings say so, then applies the chosen shuffle the
     * chosen number of times.
     *
     * @param initialDeck the deck to start from; it is not changed
     * @return a new shuffled deck
     */
    public Deck prepareDeck(Deck initialDeck) {
        List<Card> drawOrder = initialDeck.getDrawOrder();
        if (randomStart) {
            drawOrder = ShuffleType.RANDOM.getStrategy().shuffle(drawOrder);
        }
        for (int shuffle = 0; shuffle < times; shuffle++) {
            drawOrder = type.getStrategy().shuffle(drawOrder);
        }
        return new Deck(drawOrder);
    }

    /**
     * Returns the settings for one game of a simulation. Faro shuffles of an ordered deck are not
     * random, so each game uses one more shuffle than the game before (after the cycle it starts
     * again at 1), which gives every game a different deal.
     *
     * @param gameIndex the game's position in the simulation, from 0
     * @return the settings for that game
     */
    public ShuffleConfiguration forGame(int gameIndex) {
        if (!type.isFaro() || randomStart) {
            return this;
        }
        int gameTimes = (times - 1 + gameIndex) % type.getCycle() + 1;
        return new ShuffleConfiguration(type, gameTimes, false);
    }

    /** @return a text such as "Random", "In Faro x3 (random start)", or "Out Faro x1" */
    public String getDescription() {
        if (!type.isFaro()) {
            return type.getStrategy().getName();
        }
        String description = type.getStrategy().getName() + " x" + times;
        if (randomStart) {
            return description + " (random start)";
        }
        return description;
    }
}
