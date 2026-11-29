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
    void chosenNumberOfFarosIsApplied() {
        // Arrange
        ShuffleConfiguration twice = new ShuffleConfiguration(ShuffleType.OUT, 2, false);
        List<Card> expected = ShuffleType.OUT.getStrategy()
                .shuffle(ShuffleType.OUT.getStrategy().shuffle(ordered));

        // Act
        List<Card> shuffled = twice.prepareDeck().getDrawOrder();

        // Assert
        assertEquals(expected, shuffled);
        assertEquals("Out Faro x2", twice.getDescription());
    }

    @Test
    void simulationGamesOfAnOrderedFaroUseMoreShufflesUpToTheCycle() {
        // Arrange
        ShuffleConfiguration once = new ShuffleConfiguration(ShuffleType.OUT, 1, false);
        ShuffleConfiguration randomStart = new ShuffleConfiguration(ShuffleType.OUT, 1, true);

        // Act and Assert
        assertEquals(3, once.forGame(2).times());
        assertEquals(1, once.forGame(OUT_FARO_CYCLE).times());
        assertEquals(randomStart, randomStart.forGame(5));
    }

    @Test
    void invalidShuffleSettingsAreRejected() {
        // Act and Assert
        assertThrows(IllegalArgumentException.class,
                () -> new ShuffleConfiguration(ShuffleType.OUT, OUT_FARO_CYCLE + 1, false));
        assertThrows(IllegalArgumentException.class,
                () -> new ShuffleConfiguration(ShuffleType.RANDOM, 1, true));
    }

    @Test
    void noShuffleKeepsTheOrder() {
        // Act
        List<Card> kept = ShuffleType.NONE.getStrategy().shuffle(ordered);

        // Assert
        assertEquals(ordered, kept);
    }
}
