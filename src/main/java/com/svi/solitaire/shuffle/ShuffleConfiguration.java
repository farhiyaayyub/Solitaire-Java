package com.svi.solitaire.shuffle;

import java.util.List;
import java.util.Objects;

import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;

/**
 * The player's shuffle settings: the shuffle, how many times to apply it, and whether to mix the
 * deck randomly first.
 *
 * @author Farhiya Ayyub
 */
public record ShuffleConfiguration(ShuffleType type, int times, boolean randomStart) {
    public static final ShuffleConfiguration RANDOM =
            new ShuffleConfiguration(ShuffleType.RANDOM, 1, false);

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

    public ShuffleConfiguration forGame(int gameIndex) {
        // A Faro shuffle is not random, so each game adds one shuffle to get a different deal.
        if (!type.isFaro() || randomStart) {
            return this;
        }
        int gameTimes = (times - 1 + gameIndex) % type.getCycle() + 1;
        return new ShuffleConfiguration(type, gameTimes, false);
    }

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
