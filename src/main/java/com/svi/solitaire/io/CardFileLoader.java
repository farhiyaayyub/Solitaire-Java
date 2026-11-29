package com.svi.solitaire.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;

/**
 * Reads a deck from a text file of card codes such as H-A, and checks that it has exactly 52
 * different cards.
 *
 * @author Farhiya Ayyub
 */
public final class CardFileLoader {
    private static final String BYTE_ORDER_MARK = "﻿";
    private static final String SEPARATORS = "[\\s,]+";

    private final Path cardFilesFolder;

    /**
     * Creates a loader.
     *
     * @param cardFilesFolder the folder searched when only a file name such as input.txt is given
     * @throws NullPointerException if the folder is null
     */
    public CardFileLoader(Path cardFilesFolder) {
        this.cardFilesFolder = Objects.requireNonNull(cardFilesFolder);
    }

    /**
     * Reads the file line by line. Card codes may be separated by spaces, commas, or new lines,
     * and blank lines are skipped.
     *
     * @param filePath the file to read, or a bare file name in the card-files folder
     * @return the deck in file order, so the first code is drawn first
     * @throws IOException if the file is missing, is a folder, or cannot be read
     * @throws IllegalArgumentException on a bad code, a duplicate card, or not exactly 52 cards
     */
    public Deck load(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(resolveFile(filePath), StandardCharsets.UTF_8);
        List<Card> cards = new ArrayList<>();
        Set<Card> uniqueCards = new HashSet<>();
        for (int index = 0; index < lines.size(); index++) {
            int lineNumber = index + 1;
            String line = lines.get(index).replace(BYTE_ORDER_MARK, "").trim();
            if (line.isEmpty()) {
                continue;
            }
            for (String token : line.split(SEPARATORS)) {
                Card card = parseCard(token, lineNumber);
                if (!uniqueCards.add(card)) {
                    throw new IllegalArgumentException(
                            "Duplicate card " + token + " on line " + lineNumber);
                }
                cards.add(card);
            }
        }
        if (cards.size() != Deck.CARD_COUNT) {
            throw new IllegalArgumentException(
                    "Expected " + Deck.CARD_COUNT + " cards, found " + cards.size());
        }
        return new Deck(cards);
    }

    /** Finds the file; a bare name that is not in the current folder is looked up in the folder. */
    private Path resolveFile(Path requestedPath) throws IOException {
        Path resolvedPath = requestedPath;
        if (!Files.exists(requestedPath) && !requestedPath.isAbsolute()
                && requestedPath.getNameCount() == 1) {
            resolvedPath = cardFilesFolder.resolve(requestedPath);
        }
        if (Files.isDirectory(resolvedPath)) {
            throw new IOException("'" + requestedPath + "' is a folder. Enter a card file path.");
        }
        if (!Files.exists(resolvedPath)) {
            throw new IOException(
                    "File not found: " + requestedPath + ". Enter a valid card file path.");
        }
        return resolvedPath;
    }

    /** Turns one code such as H-A (any case) into a card; the error names the line. */
    private Card parseCard(String token, int lineNumber) {
        String[] parts = token.toUpperCase(Locale.ROOT).split("-", -1);
        if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            throw new IllegalArgumentException("Invalid format '" + token + "' on line "
                    + lineNumber + ". Use suit-rank, for example D-2.");
        }
        return new Card(parseSuit(parts[0], lineNumber), parseRank(parts[1], lineNumber));
    }

    /** Returns the suit whose code matches (H, D, C, or S). */
    private Suit parseSuit(String suitCode, int lineNumber) {
        for (Suit suit : Suit.values()) {
            if (suit.getCode().equals(suitCode)) {
                return suit;
            }
        }
        throw new IllegalArgumentException("Unknown suit '" + suitCode + "' on line "
                + lineNumber + ". Allowed: H, D, C, S.");
    }

    /** Returns the rank whose symbol matches (A, 2 to 10, J, Q, or K). */
    private Rank parseRank(String rankSymbol, int lineNumber) {
        for (Rank rank : Rank.values()) {
            if (rank.getSymbol().equals(rankSymbol)) {
                return rank;
            }
        }
        throw new IllegalArgumentException("Unknown rank '" + rankSymbol + "' on line "
                + lineNumber + ". Allowed: A, 2-10, J, Q, K.");
    }
}
