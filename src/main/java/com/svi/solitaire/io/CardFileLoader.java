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

    public CardFileLoader(Path cardFilesFolder) {
        this.cardFilesFolder = Objects.requireNonNull(cardFilesFolder);
    }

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

    private Card parseCard(String token, int lineNumber) {
        String[] parts = token.toUpperCase(Locale.ROOT).split("-", -1);
        if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            throw new IllegalArgumentException("Invalid format '" + token + "' on line "
                    + lineNumber + ". Use suit-rank, for example D-2.");
        }
        return new Card(parseSuit(parts[0], lineNumber), parseRank(parts[1], lineNumber));
    }

    private Suit parseSuit(String suitCode, int lineNumber) {
        for (Suit suit : Suit.values()) {
            if (suit.getCode().equals(suitCode)) {
                return suit;
            }
        }
        throw new IllegalArgumentException("Unknown suit '" + suitCode + "' on line "
                + lineNumber + ". Allowed: H, D, C, S.");
    }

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
