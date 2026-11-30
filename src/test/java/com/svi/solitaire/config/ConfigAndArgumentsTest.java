package com.svi.solitaire.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.shuffle.ShuffleType;

class ConfigAndArgumentsTest {
    private static final int MAX_GAMES = 100;

    @TempDir
    private Path folder;

    @Test
    void missingSettingsFileMeansTheDefaults() throws IOException {
        // Act
        GameConfig config = GameConfig.load(folder.resolve("none.properties"));

        // Assert
        assertEquals(3000, config.maxMoves());
        assertEquals(MAX_GAMES, config.maxGameCount());
    }

    @Test
    void settingsFileReplacesADefault() throws IOException {
        // Arrange
        Path file = Files.writeString(folder.resolve("s.properties"), "solver.maxMoves=500");

        // Act
        GameConfig config = GameConfig.load(file);

        // Assert
        assertEquals(500, config.maxMoves());
    }

    @Test
    void unknownOrInvalidSettingIsRejected() throws IOException {
        // Arrange
        Path unknown = Files.writeString(folder.resolve("u.properties"), "solver.speed=1");
        Path zero = Files.writeString(folder.resolve("z.properties"), "solver.maxMoves=0");

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> GameConfig.load(unknown));
        assertThrows(IllegalArgumentException.class, () -> GameConfig.load(zero));
    }

    @Test
    void noArgumentsMeansOneRandomDrawOneGameWithAStandardDeck() {
        // Act
        Arguments arguments = Arguments.parse(new String[0], MAX_GAMES);

        // Assert
        assertTrue(arguments.isStandardDeck());
        assertEquals(ShuffleType.RANDOM, arguments.shuffle());
        assertEquals(DrawMode.ONE, arguments.drawMode());
        assertEquals(1, arguments.games());
    }

    @Test
    void namedArgumentsAreReadInAnyOrder() {
        // Arrange
        String[] args = {"games=50", "draw=3", "shuffle=in", "deck=input.txt"};

        // Act
        Arguments arguments = Arguments.parse(args, MAX_GAMES);

        // Assert
        assertFalse(arguments.isStandardDeck());
        assertEquals("input.txt", arguments.deck());
        assertEquals(ShuffleType.IN, arguments.shuffle());
        assertEquals(DrawMode.THREE, arguments.drawMode());
        assertEquals(50, arguments.games());
    }

    @Test
    void wrongArgumentsAreRejected() {
        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> parse("speed=2"));
        assertThrows(IllegalArgumentException.class, () -> parse("draw=2"));
        assertThrows(IllegalArgumentException.class, () -> parse("shuffle=twice"));
        assertThrows(IllegalArgumentException.class, () -> parse("games=0"));
        assertThrows(IllegalArgumentException.class, () -> parse("games=101"));
        assertThrows(IllegalArgumentException.class, () -> parse("games=x"));
    }

    private static Arguments parse(String argument) {
        return Arguments.parse(new String[] {argument}, MAX_GAMES);
    }
}
