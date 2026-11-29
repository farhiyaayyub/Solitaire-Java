package com.svi.solitaire.shuffle;

import java.util.List;
import java.util.Objects;

import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;

/**
 * The player's shuffle settings.
 *
 * @author Farhiya Ayyub
 */
public record ShuffleConfiguration(ShuffleType type, boolean randomStart) {
    public static final ShuffleConfiguration RANDOM =
            new ShuffleConfiguration(ShuffleType.RANDOM, false);

    public ShuffleConfiguration {
        Objects.requireNonNull(type, "type");
        if (randomStart && !type.isFaro()) {
            throw new IllegalArgumentException("Only Faro shuffles start from a randomized deck");
        }
    }

    /** @return the shuffled deck */
    public Deck prepareDeck() {
        return prepareDeck(new Deck());
    }

    /**
     * Mixes the deck randomly first if the settings say so, then applies the chosen shuffle.
     *
     * @param initialDeck the deck to start from; it is not changed
     * @return a new shuffled deck
     */
    public Deck prepareDeck(Deck initialDeck) {
        List<Card> drawOrder = initialDeck.getDrawOrder();
        // A Faro shuffle is not random; without a random start every game would be the same deal.
        if (randomStart) {
            drawOrder = ShuffleType.RANDOM.getStrategy().shuffle(drawOrder);
        }
        return new Deck(type.getStrategy().shuffle(drawOrder));
    }
}
