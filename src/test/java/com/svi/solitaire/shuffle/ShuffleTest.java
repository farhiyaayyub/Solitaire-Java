package com.svi.solitaire.shuffle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;

class ShuffleTest {
    private static final int OUT_FARO_CYCLE = 8;
    private final List<Card> ordered = new Deck().getDrawOrder();

    @Test
    void outFaroKeepsTheTopAndBottomCards() {
        // Act
        List<Card> shuffled = ShuffleType.OUT.getStrategy().shuffle(ordered);

        // Assert
        assertEquals(ordered.getFirst(), shuffled.getFirst());
        assertEquals(ordered.getLast(), shuffled.getLast());
        assertEquals(ordered.get(26), shuffled.get(1));
    }

    @Test
    void inFaroMovesTheTopCardToSecondPlace() {
        // Act
        List<Card> shuffled = ShuffleType.IN.getStrategy().shuffle(ordered);

        // Assert
        assertEquals(ordered.getFirst(), shuffled.get(1));
        assertEquals(ordered.get(26), shuffled.getFirst());
    }

    @Test
    void eightOutFarosRestoreTheOriginalOrder() {
        // Arrange
        List<Card> cards = ordered;

        // Act
        for (int shuffle = 0; shuffle < OUT_FARO_CYCLE; shuffle++) {
            cards = ShuffleType.OUT.getStrategy().shuffle(cards);
        }

        // Assert
        assertEquals(ordered, cards);
    }

    @Test
    void randomShuffleKeepsTheSameCards() {
        // Act
        List<Card> shuffled = ShuffleType.RANDOM.getStrategy().shuffle(ordered);

        // Assert
        assertEquals(new HashSet<>(ordered), new HashSet<>(shuffled));
        assertNotEquals(ordered, shuffled);
    }

    @Test
    void faroOfAnOrderedDeckIsAlwaysTheSameDeal() {
        // Arrange
        ShuffleConfiguration faro = new ShuffleConfiguration(ShuffleType.OUT, false);

        // Act
        List<Card> first = faro.prepareDeck(new Deck()).getDrawOrder();
        List<Card> second = faro.prepareDeck(new Deck()).getDrawOrder();

        // Assert
        assertEquals(ShuffleType.OUT.getStrategy().shuffle(ordered), first);
        assertEquals(first, second);
    }

    @Test
    void randomStartIsOnlyForFaroShuffles() {
        // Act and Assert
        assertThrows(IllegalArgumentException.class,
                () -> new ShuffleConfiguration(ShuffleType.RANDOM, true));
    }

    @Test
    void noShuffleKeepsTheOrder() {
        // Act
        List<Card> kept = ShuffleType.NONE.getStrategy().shuffle(ordered);

        // Assert
        assertEquals(ordered, kept);
    }
}
