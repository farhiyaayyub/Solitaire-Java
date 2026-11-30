package com.svi.solitaire.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

import com.svi.solitaire.config.Arguments;
import com.svi.solitaire.game.GameController;
import com.svi.solitaire.shuffle.ShuffleType;

/**
 * The interactive menu; its answers become the same Arguments as a batch run.
 *
 * @author Farhiya Ayyub
 */
public final class ConsoleMenu {
    private static final String FIRST = "1";
    private static final String SECOND = "2";
    private static final String THIRD = "3";
    private static final String QUIT = "q";
    private static final String YES = "y";
    private static final Map<String, ShuffleType> SHUFFLES =
            Map.of(FIRST, ShuffleType.RANDOM, THIRD, ShuffleType.NONE);
    private static final Map<String, ShuffleType> FAROS =
            Map.of(FIRST, ShuffleType.IN, SECOND, ShuffleType.OUT);
    private static final String RANDOM_OPTION = "[1] Random           - mix the cards randomly";
    private static final String PERFECT_OPTION =
            "[2] Perfect shuffle  - split the deck in half and interleave (Faro)";
    private static final String NO_SHUFFLE_OPTION =
            "[3] No shuffle       - keep the exact card order from the file";

    private final Scanner scanner;
    private final PrintStream out;
    private final CardFileLoader loader;
    private final int maxGames;

    public ConsoleMenu(InputStream in, PrintStream out, CardFileLoader loader, int maxGames) {
        this.scanner = new Scanner(Objects.requireNonNull(in));
        this.out = Objects.requireNonNull(out);
        this.loader = Objects.requireNonNull(loader);
        this.maxGames = maxGames;
    }

    public void playUntilQuit(GameController controller) throws IOException {
        out.println("WELCOME TO KLONDIKE SOLITAIRE");
        do {
            Optional<Arguments> choices = askChoices();
            if (choices.isEmpty()) {
                return;
            }
            controller.run(choices.get());
        } while (isYes("\nPlay again? Type y (yes) or n (no):\n> "));
        out.println("Thank you for playing!");
    }

    public Optional<Arguments> askChoices() {
        Optional<String> source = menu("Choose a deck", FIRST + SECOND,
                "[1] Standard deck  - a normal 52-card deck",
                "[2] Card file      - use your own 52 cards from a file (input.txt)");
        boolean fromFile = source.filter(SECOND::equals).isPresent();
        // flatMap asks the next question only if the previous one was answered, so q stops here.
        Optional<String> deck = source.flatMap(answered -> askDeck(fromFile));
        Optional<String> shuffle = deck.flatMap(answered -> askShuffle(fromFile));
        Optional<String> draw = shuffle.flatMap(answered -> askDraw());
        Optional<String> games = draw.flatMap(answered -> askGames(fromFile));
        if (games.isEmpty()) {
            return Optional.empty();
        }
        String[] answers = {Arguments.DECK + "=" + deck.get(),
            Arguments.SHUFFLE + "=" + shuffle.get(), Arguments.DRAW + "=" + draw.get(),
            Arguments.GAMES + "=" + games.get()};
        return Optional.of(Arguments.parse(answers, maxGames));
    }

    private Optional<String> askDeck(boolean fromFile) {
        if (!fromFile) {
            return Optional.of(Arguments.STANDARD_DECK);
        }
        while (true) {
            Optional<String> fileName = read("\nType the card file name (for example input.txt), "
                    + "or q to exit:\n> ");
            if (fileName.isEmpty() || loads(fileName.get())) {
                return fileName;
            }
        }
    }

    private boolean loads(String fileName) {
        try {
            loader.load(Path.of(fileName));
            out.println("  OK - loaded 52 unique cards from " + fileName + ".");
            return true;
        } catch (IOException | IllegalArgumentException e) {
            out.println("  " + e.getMessage() + " Please try again.");
            return false;
        }
    }

    private Optional<String> askShuffle(boolean fromFile) {
        Optional<String> choice;
        if (fromFile) {
            choice = menu("Choose how to shuffle", FIRST + SECOND + THIRD, RANDOM_OPTION,
                    PERFECT_OPTION, NO_SHUFFLE_OPTION);
        } else {
            choice = menu("Choose how to shuffle", FIRST + SECOND, RANDOM_OPTION, PERFECT_OPTION);
        }
        if (choice.isEmpty() || SECOND.equals(choice.get())) {
            return choice.flatMap(answered -> askFaro());
        }
        return choice.map(SHUFFLES::get).map(ConsoleMenu::nameOf);
    }

    private Optional<String> askFaro() {
        return menu("Which perfect shuffle?", FIRST + SECOND,
                "[1] In-Faro   - the top card moves to 2nd place",
                "[2] Out-Faro  - the top and bottom cards stay in place")
                .map(FAROS::get).map(ConsoleMenu::nameOf);
    }

    private static String nameOf(ShuffleType type) {
        return type.name().toLowerCase(Locale.ROOT);
    }

    private Optional<String> askDraw() {
        return menu("How many cards to turn from the stock each time?", FIRST + THIRD,
                "[1] Draw 1  - turn 1 card at a time", "[3] Draw 3  - turn 3 cards at a time");
    }

    private Optional<String> askGames(boolean fromFile) {
        // A card file is one fixed deal, so it is always watched as one game.
        if (fromFile) {
            return Optional.of(FIRST);
        }
        Optional<String> mode = menu("What do you want to do?", FIRST + SECOND,
                "[1] Watch one game  - see every move on the board",
                "[2] Test win rate   - play many games quickly and show only the results");
        if (mode.filter(FIRST::equals).isPresent()) {
            return mode;
        }
        return mode.flatMap(answered -> askNumber("How many games should be played?"));
    }

    private Optional<String> askNumber(String question) {
        String prompt = "\n" + question + " (1 to " + maxGames + "), or q to exit:\n> ";
        while (true) {
            Optional<String> answer = read(prompt);
            if (answer.isEmpty() || isGameCount(answer.get())) {
                return answer;
            }
            out.println("  Enter a whole number from 1 to " + maxGames + ", or q to exit.");
        }
    }

    private boolean isGameCount(String answer) {
        try {
            int games = Integer.parseInt(answer);
            return games >= 1 && games <= maxGames;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private Optional<String> menu(String title, String allowed, String... options) {
        StringBuilder prompt = new StringBuilder("\n").append(title).append('\n');
        for (String option : options) {
            prompt.append("  ").append(option).append('\n');
        }
        prompt.append("  [q] Exit\nType your choice and press Enter:\n> ");
        while (true) {
            Optional<String> answer = read(prompt.toString());
            if (answer.isEmpty() || answer.get().length() == 1 && allowed.contains(answer.get())) {
                return answer;
            }
            out.println("  \"" + answer.get() + "\" is not an option. Type one of: "
                    + String.join(", ", allowed.split("")) + ", or q.");
        }
    }

    private boolean isYes(String prompt) {
        return read(prompt).filter(YES::equalsIgnoreCase).isPresent();
    }

    private Optional<String> read(String prompt) {
        out.print(prompt);
        if (!scanner.hasNextLine()) {
            return Optional.empty();
        }
        String answer = scanner.nextLine().trim();
        if (QUIT.equalsIgnoreCase(answer)) {
            return Optional.empty();
        }
        return Optional.of(answer);
    }
}
