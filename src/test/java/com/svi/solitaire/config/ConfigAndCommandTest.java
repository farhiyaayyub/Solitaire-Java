package com.svi.solitaire.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.svi.solitaire.enums.Command;
import com.svi.solitaire.enums.DrawMode;

class ConfigAndCommandTest {
    @TempDir
    private Path folder;

    @Test
    void missingSettingsFileMeansTheDefaults() throws IOException {
        // Act
        GameConfig config = GameConfig.load(folder.resolve("none.properties"));

        // Assert
        assertEquals(3000, config.maxMoves());
        assertEquals(100, config.defaultGameCount());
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
    void commandsAndOptionsAreRead() {
        // Arrange
        String[] random = {"random", "--compact", "500"};

        // Act
        Command command = Command.parse(random);

        // Assert
        assertEquals(Command.RANDOM, command);
        assertTrue(Command.isCompact(random));
        assertEquals(500, Command.intArgument(random, Command.MOVES_INDEX, 1));
        assertEquals(Command.MENU, Command.parse(new String[0]));
        assertFalse(Command.isCompact(new String[] {"guaranteed", "--verbose"}));
    }

    @Test
    void flagsMayStandAnywhereAndAreRemovedFromTheArguments() {
        // Arrange
        String[] args = {"simulate", "--draw3", "50", "--no-color"};

        // Act
        String[] words = Command.withoutFlags(args);
        Command command = Command.parse(words);

        // Assert
        assertEquals(List.of("simulate", "50"), List.of(words));
        assertEquals(DrawMode.THREE, command.drawMode(args));
        assertTrue(Command.hasFlag(args, Command.NO_COLOR));
        assertThrows(IllegalArgumentException.class,
                () -> Command.GUARANTEED.drawMode(new String[] {"guaranteed", "--draw3"}));
    }

    @Test
    void wrongCommandsAreRejected() {
        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> Command.parse(new String[] {"x"}));
        assertThrows(IllegalArgumentException.class,
                () -> Command.parse(new String[] {"validate"}));
        assertThrows(IllegalArgumentException.class,
                () -> Command.parse(new String[] {"random", "--foo"}));
        assertThrows(IllegalArgumentException.class,
                () -> Command.intArgument(new String[] {"simulate", "x"}, 1, 1));
    }
}
