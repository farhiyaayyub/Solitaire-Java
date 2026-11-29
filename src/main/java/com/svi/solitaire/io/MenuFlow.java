package com.svi.solitaire.io;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.PlayMode;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.shuffle.ShuffleConfiguration;
import com.svi.solitaire.shuffle.ShuffleType;

/**
 * Asks the menu questions in order (deck, shuffle, draw mode, play mode, game count) and returns
 * the finished settings.
 *
 * @author Farhiya Ayyub
 */
public final class MenuFlow {
    private static final String FIRST = "1";
    private static final String SECOND = "2";
    private static final String THIRD = "3";
    private static final String SHUFFLE_TITLE = "Choose how to shuffle";
    private static final String RANDOM_OPTION =
            "[1] Random           - mix the cards randomly";
    private static final String PERFECT_OPTION =
            "[2] Perfect shuffle  - split the deck in half and interleave (Faro)";
    private static final String NO_SHUFFLE_OPTION =
            "[3] No shuffle       - keep the exact card order from the file";

    private final ConsoleInput input;

    /** The settings chosen in one round of the menu. */
    public record Settings(Deck deck, ShuffleConfiguration shuffle, DrawMode drawMode,
            PlayMode playMode, int gameCount) {
    }

    public MenuFlow(ConsoleInput input) {
        this.input = Objects.requireNonNull(input);
    }

    public Optional<Settings> ask() {
        Optional<String> source = input.menu("Choose a deck", FIRST + SECOND,
                "[1] Standard deck  - a normal 52-card deck",
                "[2] Card file      - use your own 52 cards from a file (input.txt)");
        if (source.isEmpty()) {
            return Optional.empty();
        }
        boolean fromFile = SECOND.equals(source.get());
        // flatMap asks the next question only if the previous one was answered, so q stops here.
        Optional<Deck> deck = askDeck(fromFile);
        Optional<ShuffleConfiguration> shuffle = deck.flatMap(answered -> askShuffle(fromFile));
        Optional<DrawMode> drawMode = shuffle.flatMap(answered -> askDrawMode());
        if (drawMode.isEmpty()) {
            return Optional.empty();
        }
        if (fromFile) {
            // A card file is one fixed deal, so a win-rate test over it would repeat one game.
            return Optional.of(new Settings(deck.get(), shuffle.get(), drawMode.get(),
                    PlayMode.WATCH_ONE, 1));
        }
        return askPlayMode(deck.get(), shuffle.get(), drawMode.get());
    }

    private Optional<Deck> askDeck(boolean fromFile) {
        if (fromFile) {
            return input.loadDeck();
        }
        return Optional.of(new Deck());
    }

    private Optional<Settings> askPlayMode(Deck deck, ShuffleConfiguration shuffle,
            DrawMode drawMode) {
        Optional<String> mode = input.menu("What do you want to do?", FIRST + SECOND,
                "[1] Watch one game  - see every move on the board",
                "[2] Test win rate   - play many games quickly and show only the results");
        if (mode.isEmpty()) {
            return Optional.empty();
        }
        if (FIRST.equals(mode.get())) {
            return Optional.of(new Settings(deck, shuffle, drawMode, PlayMode.WATCH_ONE, 1));
        }
        OptionalInt gameCount = input.gameCount();
        if (gameCount.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new Settings(deck, shuffle, drawMode, PlayMode.TEST_WIN_RATE,
                gameCount.getAsInt()));
    }

    private Optional<ShuffleConfiguration> askShuffle(boolean fromFile) {
        Optional<String> selected;
        if (fromFile) {
            selected = input.menu(SHUFFLE_TITLE, FIRST + SECOND + THIRD,
                    RANDOM_OPTION, PERFECT_OPTION, NO_SHUFFLE_OPTION);
        } else {
            selected = input.menu(SHUFFLE_TITLE, FIRST + SECOND, RANDOM_OPTION, PERFECT_OPTION);
        }
        if (selected.isEmpty()) {
            return Optional.empty();
        }
        if (FIRST.equals(selected.get())) {
            return Optional.of(ShuffleConfiguration.RANDOM);
        }
        if (THIRD.equals(selected.get())) {
            return Optional.of(new ShuffleConfiguration(ShuffleType.NONE, 1, false));
        }
        return askFaro(fromFile);
    }

    private Optional<ShuffleConfiguration> askFaro(boolean fromFile) {
        Optional<String> faro = input.menu("Which perfect shuffle?", FIRST + SECOND,
                "[1] In-Faro   - the top card moves to 2nd place",
                "[2] Out-Faro  - the top and bottom cards stay in place");
        if (faro.isEmpty()) {
            return Optional.empty();
        }
        ShuffleType type = ShuffleType.OUT;
        if (FIRST.equals(faro.get())) {
            type = ShuffleType.IN;
        }
        OptionalInt times = input.number("How many perfect shuffles?", type.getCycle());
        Optional<String> start = Optional.of(FIRST);
        if (times.isPresent() && !fromFile) {
            start = input.menu("Start from which deck?", FIRST + SECOND,
                    "[1] Ordered deck  - see exactly what the perfect shuffle does",
                    "[2] Random deck   - mix the cards first, so every game is different");
        }
        if (times.isEmpty() || start.isEmpty()) {
            return Optional.empty();
        }
        boolean randomStart = SECOND.equals(start.get());
        return Optional.of(new ShuffleConfiguration(type, times.getAsInt(), randomStart));
    }

    private Optional<DrawMode> askDrawMode() {
        Optional<String> selected = input.menu(
                "How many cards to turn from the stock each time?", FIRST + THIRD,
                "[1] Draw 1  - turn 1 card at a time",
                "[3] Draw 3  - turn 3 cards at a time");
        if (selected.isEmpty()) {
            return Optional.empty();
        }
        if (THIRD.equals(selected.get())) {
            return Optional.of(DrawMode.THREE);
        }
        return Optional.of(DrawMode.ONE);
    }
}
