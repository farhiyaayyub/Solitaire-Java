package com.svi.solitaire.config;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.shuffle.ShuffleType;

/**
 * The player's choices for one run, read once from the command line, such as
 * {@code deck=input.txt shuffle=in draw=3 games=100}. Every choice is optional.
 *
 * @param deck "standard" for a new deck, or the name or path of a card file
 * @param shuffle how to shuffle the deck
 * @param drawMode how many cards one draw turns over
 * @param games how many games to play; with 1 every move is shown
 * @author Farhiya Ayyub
 */
public record Arguments(String deck, ShuffleType shuffle, DrawMode drawMode, int games) {
    public static final String STANDARD_DECK = "standard";
    public static final String USAGE = "Usage: [deck=standard|<card file>] "
            + "[shuffle=random|in|out|none] [draw=1|3] [games=<count>]";

    private static final String DECK = "deck";
    private static final String SHUFFLE = "shuffle";
    private static final String DRAW = "draw";
    private static final String GAMES = "games";

    public boolean isStandardDeck() {
        return STANDARD_DECK.equals(deck);
    }

    /**
     * Reads the choices; a choice that is not given keeps its default.
     *
     * @param args the command-line arguments, each written as name=value
     * @param maxGames the highest game count allowed by the settings
     * @return the choices
     * @throws IllegalArgumentException for an unknown name or an invalid value
     */
    public static Arguments parse(String[] args, int maxGames) {
        Map<String, String> values = new HashMap<>(Map.of(DECK, STANDARD_DECK,
                SHUFFLE, ShuffleType.RANDOM.name(), DRAW, "1", GAMES, "1"));
        for (String argument : args) {
            String[] pair = argument.split("=", 2);
            if (pair.length != 2 || !values.containsKey(pair[0])) {
                throw new IllegalArgumentException("Unknown argument '" + argument + "'. " + USAGE);
            }
            values.put(pair[0], pair[1]);
        }
        return new Arguments(values.get(DECK), parseShuffle(values.get(SHUFFLE)),
                parseDrawMode(values.get(DRAW)), parseGames(values.get(GAMES), maxGames));
    }

    private static ShuffleType parseShuffle(String value) {
        for (ShuffleType type : ShuffleType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("shuffle must be random, in, out or none, but is '"
                + value.toLowerCase(Locale.ROOT) + "'");
    }

    private static DrawMode parseDrawMode(String value) {
        for (DrawMode mode : DrawMode.values()) {
            if (String.valueOf(mode.getCardCount()).equals(value)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("draw must be 1 or 3, but is '" + value + "'");
    }

    private static int parseGames(String value, int maxGames) {
        try {
            int games = Integer.parseInt(value);
            if (games >= 1 && games <= maxGames) {
                return games;
            }
        } catch (NumberFormatException e) {
            // Not a number: fall through to the error below.
        }
        throw new IllegalArgumentException(
                "games must be a whole number from 1 to " + maxGames + ", but is '" + value + "'");
    }
}
