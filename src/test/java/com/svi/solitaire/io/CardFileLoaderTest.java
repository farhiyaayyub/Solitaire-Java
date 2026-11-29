package com.svi.solitaire.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;

class CardFileLoaderTest {
    private static final Path CARD_FILES = Path.of("card-files");

    @TempDir
    private Path folder;

    @Test
    void bundledFileLoadsInFileOrder() throws IOException {
        // Arrange
        CardFileLoader loader = new CardFileLoader(CARD_FILES);

        // Act
        Deck deck = loader.load(Path.of("input.txt"));

        // Assert
        Card first = deck.getDrawOrder().getFirst();
        String firstCode = Files.readString(CARD_FILES.resolve("input.txt")).trim()
                .split("\\s+")[0];
        assertEquals(firstCode.toUpperCase(Locale.ROOT), first.getCode());
    }

    @Test
    void commasAndLowerCaseAreAccepted() throws IOException {
        // Arrange
        String cards = Files.readString(CARD_FILES.resolve("input.txt")).trim()
                .replaceAll("\\s+", ",").toLowerCase(Locale.ROOT);
        Path file = Files.writeString(folder.resolve("commas.txt"), cards);

        // Act
        Deck deck = new CardFileLoader(folder).load(file);

        // Assert
        assertEquals(Deck.CARD_COUNT, deck.getDrawOrder().size());
    }

    @Test
    void errorNamesTheLineOfADuplicateCard() {
        // Arrange
        CardFileLoader loader = new CardFileLoader(CARD_FILES);

        // Act
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> loader.load(Path.of("duplicate.txt")));

        // Assert
        assertTrue(error.getMessage().contains("Duplicate card H-A on line 4"));
    }

    @Test
    void unknownSuitAndBadFormatAreRejected() throws IOException {
        // Arrange
        Path badSuit = Files.writeString(folder.resolve("suit.txt"), "Z-K");
        Path badFormat = Files.writeString(folder.resolve("format.txt"), "D2");
        CardFileLoader loader = new CardFileLoader(folder);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> loader.load(badSuit));
        assertThrows(IllegalArgumentException.class, () -> loader.load(badFormat));
    }

    @Test
    void missingFileGivesAFileError() {
        // Arrange
        CardFileLoader loader = new CardFileLoader(folder);

        // Act and Assert
        assertThrows(IOException.class, () -> loader.load(Path.of("missing.txt")));
    }
}
