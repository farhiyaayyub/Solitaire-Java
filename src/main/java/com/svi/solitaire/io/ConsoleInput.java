package com.svi.solitaire.io;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;

import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;

/**
 * Asks the player questions in the console and reads the answers, asking again until the answer is
 * valid.
 *
 * @author Farhiya Ayyub
 */
public final class ConsoleInput {
    private static final String CANCEL = "q";
    private static final String YES = "y";
    private static final String YES_OR_NO = "yn";

    private final Scanner scanner;
    private final PrintStream out;
    private final CardFileLoader cardFileLoader;
    private final int maxGameCount;

    public ConsoleInput(Scanner scanner, PrintStream out, CardFileLoader cardFileLoader,
            int maxGameCount) {
        this.scanner = Objects.requireNonNull(scanner);
        this.out = Objects.requireNonNull(out);
        this.cardFileLoader = Objects.requireNonNull(cardFileLoader);
        if (maxGameCount < 1) {
            throw new IllegalArgumentException("The maximum game count must be at least 1");
        }
        this.maxGameCount = maxGameCount;
    }

    public Optional<String> menu(String title, String allowedChoices, String... options) {
        StringBuilder prompt = new StringBuilder("\n").append(title).append('\n');
        for (String option : options) {
            prompt.append("  ").append(option).append('\n');
        }
        prompt.append("  [q] Exit\nType your choice and press Enter:\n> ");
        return choice(prompt.toString(), allowedChoices);
    }

    public Optional<Deck> loadDeck() {
        while (true) {
            String fileName = readExact(
                    "\nType the card file name (for example input.txt), or q to exit:\n> ");
            if (CANCEL.equalsIgnoreCase(fileName)) {
                return Optional.empty();
            }
            try {
                Deck deck = cardFileLoader.load(Path.of(fileName));
                out.println("  OK - loaded 52 unique cards from " + fileName + ".");
                return Optional.of(deck);
            } catch (IOException | InvalidPathException exception) {
                showError("File error: " + exception.getMessage());
            } catch (IllegalArgumentException exception) {
                showError("Invalid card file: " + exception.getMessage());
            }
            showError("Please check the file name and try again.");
        }
    }

    public OptionalInt gameCount() {
        return number("How many games should be played?", maxGameCount);
    }

    /**
     * Asks for a whole number from 1 to the maximum.
     *
     * @param question the question to show
     * @param maximum the highest accepted number
     * @return the number, or empty if the player types q
     */
    public OptionalInt number(String question, int maximum) {
        return readNumber("\n" + question + " (1 to " + maximum + "), or q to exit:\n> ",
                maximum);
    }

    public boolean wantsToWatchSimulationGame() {
        return isYes("\nWatch game 1 move by move? Type y (yes) or n (no):\n> ");
    }

    public boolean playAgain() {
        return isYes("\nPlay again? Type y (yes) or n (no):\n> ");
    }

    public Optional<Move> selectMove(List<Move> moves) {
        if (moves.isEmpty()) {
            return Optional.empty();
        }
        OptionalInt number = readNumber("\nChoose a move number, or q to exit:\n> ", moves.size());
        if (number.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(moves.get(number.getAsInt() - 1));
    }

    private boolean isYes(String prompt) {
        return choice(prompt, YES_OR_NO).filter(YES::equals).isPresent();
    }

    private Optional<String> choice(String prompt, String allowedChoices) {
        while (true) {
            String input = read(prompt);
            if (CANCEL.equals(input)) {
                return Optional.empty();
            }
            if (input.length() == 1 && allowedChoices.contains(input)) {
                return Optional.of(input);
            }
            showError("\"" + input + "\" is not an option. Type one of: "
                    + String.join(", ", allowedChoices.split("")) + ", or q.");
        }
    }

    private OptionalInt readNumber(String prompt, int maximum) {
        while (true) {
            String input = read(prompt);
            if (CANCEL.equals(input)) {
                return OptionalInt.empty();
            }
            try {
                int number = Integer.parseInt(input);
                if (number >= 1 && number <= maximum) {
                    return OptionalInt.of(number);
                }
            } catch (NumberFormatException e) {
                // Not a number: fall through to the error message below.
            }
            showError("Enter a whole number from 1 to " + maximum + ", or q to exit.");
        }
    }

    private void showError(String message) {
        out.println("  " + ConsoleColor.RED.paint(message));
    }

    private String read(String prompt) {
        return readExact(prompt).toLowerCase(Locale.ROOT);
    }

    private String readExact(String prompt) {
        out.print(prompt);
        if (scanner.hasNextLine()) {
            return scanner.nextLine().trim();
        }
        return CANCEL;
    }
}
