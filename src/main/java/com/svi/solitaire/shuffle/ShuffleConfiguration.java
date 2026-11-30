package com.svi.solitaire.shuffle;

import java.util.List;
import java.util.Objects;

import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;

/**
 * The chosen shuffle, and whether to mix the deck randomly before a Faro shuffle.
 *
 * @author Farhiya Ayyub
 */
public record ShuffleConfiguration(ShuffleType type, boolean randomStart) {

    public ShuffleConfiguration {
        Objects.requireNonNull(type, "type");
        if (randomStart && !type.isFaro()) {
            throw new IllegalArgumentException("Only Faro shuffles start from a randomized deck");
        }
    }

    public Deck prepareDeck(Deck initialDeck) {
        List<Card> drawOrder = initialDeck.getDrawOrder();
        // A Faro shuffle is not random; without a random start every game would be the same deal.
        if (randomStart) {
            drawOrder = ShuffleType.RANDOM.getStrategy().shuffle(drawOrder);
        }
        return new Deck(type.getStrategy().shuffle(drawOrder));
    }
}
