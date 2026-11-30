package com.svi.solitaire.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.svi.solitaire.config.Arguments;
import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.shuffle.ShuffleType;

class ConsoleMenuTest {
    private static final int MAX_GAMES = 100;

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @Test
    void testWinRateWithAPerfectShuffle() {
        // Arrange: standard deck, perfect shuffle, In-Faro, Draw 3, test win rate, 20 games
        ConsoleMenu menu = menu("1\n2\n1\n3\n2\n20\n");

        // Act
        Arguments choices = menu.askChoices().orElseThrow();

        // Assert
        assertTrue(choices.isStandardDeck());
        assertEquals(ShuffleType.IN, choices.shuffle());
        assertEquals(DrawMode.THREE, choices.drawMode());
        assertEquals(20, choices.games());
    }

    @Test
    void cardFileIsAskedAgainUntilItLoadsAndIsWatchedAsOneGame() {
        // Arrange: card file, a missing file, then input.txt, no shuffle, Draw 1
        ConsoleMenu menu = menu("2\nmissing.txt\ninput.txt\n3\n1\n");

        // Act
        Arguments choices = menu.askChoices().orElseThrow();

        // Assert
        assertEquals("input.txt", choices.deck());
        assertEquals(ShuffleType.NONE, choices.shuffle());
        assertEquals(1, choices.games());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("File not found"));
    }

    @Test
    void wrongAnswersAreAskedAgain() {
        // Arrange: x, then standard deck, 5 then random, 2 then Draw 1, win rate, 0 then 10
        ConsoleMenu menu = menu("x\n1\n5\n1\n2\n1\n2\n0\n10\n");

        // Act
        Arguments choices = menu.askChoices().orElseThrow();

        // Assert
        assertEquals(ShuffleType.RANDOM, choices.shuffle());
        assertEquals(DrawMode.ONE, choices.drawMode());
        assertEquals(10, choices.games());
        String shown = output.toString(StandardCharsets.UTF_8);
        assertTrue(shown.contains("is not an option"));
        assertTrue(shown.contains("Enter a whole number from 1 to 100"));
    }

    @Test
    void qOrTheEndOfInputQuits() {
        // Act and Assert
        assertTrue(menu("1\nq\n").askChoices().isEmpty());
        assertTrue(menu("").askChoices().isEmpty());
    }

    private ConsoleMenu menu(String typed) {
        return new ConsoleMenu(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8),
                new CardFileLoader(Path.of("card-files")), MAX_GAMES);
    }
}
