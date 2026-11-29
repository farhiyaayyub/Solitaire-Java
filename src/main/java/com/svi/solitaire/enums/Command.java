package com.svi.solitaire.enums;

import java.util.List;

/**
 * The command-line commands, with the most arguments each accepts (the command included). It
 * also reads and checks the arguments.
 *
 * @author Farhiya Ayyub
 */
public enum Command {
    MENU(1, "shuffle", "menu"),
    VALIDATE(2, "validate"),
    GUARANTEED(2, "guaranteed"),
    RANDOM(3, "random"),
    SIMULATE(3, "simulate"),
    COMPARE(3, "compare"),
    MANUAL(1, "manual"),
    HELP(1, "help", "--help");

    /** The position of the output option or the game count. */
    public static final int OPTION_INDEX = 1;
    /** The position of the move limit. */
    public static final int MOVES_INDEX = 2;
    /** The list of commands shown by help. */
    public static final String USAGE = """
            Commands:
              shuffle | menu        Interactive setup (standard deck or card file).
              validate <card-file>  Check a deck file without starting a game.
              guaranteed [--compact|--verbose]
              random [--compact|--verbose [moves]]
              simulate [count [moves]]
              compare [count [moves]]
              manual
              help""";

    private static final String COMPACT = "--compact";
    private static final String VERBOSE = "--verbose";
    private static final String HELP_HINT = ". Type help to see the commands.";

    private final int maxArguments;
    private final List<String> names;

    Command(int maxArguments, String... names) {
        this.maxArguments = maxArguments;
        this.names = List.of(names);
    }

    /**
     * Finds the command and checks its argument count and output option.
     *
     * @param args the command-line arguments; none means the menu
     * @return the command
     * @throws IllegalArgumentException for an unknown command or wrong arguments
     */
    public static Command parse(String[] args) {
        if (args.length == 0) {
            return MENU;
        }
        Command command = null;
        for (Command candidate : values()) {
            if (candidate.names.contains(args[0])) {
                command = candidate;
            }
        }
        if (command == null) {
            throw new IllegalArgumentException("Unknown command: " + args[0] + HELP_HINT);
        }
        if (args.length > command.maxArguments
                || command == VALIDATE && args.length != command.maxArguments) {
            throw new IllegalArgumentException("Wrong arguments for " + args[0] + HELP_HINT);
        }
        boolean hasOption = command == GUARANTEED || command == RANDOM;
        if (hasOption && args.length > OPTION_INDEX && !COMPACT.equals(args[OPTION_INDEX])
                && !VERBOSE.equals(args[OPTION_INDEX])) {
            throw new IllegalArgumentException("Output option must be --compact or --verbose");
        }
        return command;
    }

    /**
     * Tells whether only the final board should be printed.
     *
     * @param args the command-line arguments
     * @return true when the output option is --compact
     */
    public static boolean isCompact(String[] args) {
        return args.length > OPTION_INDEX && COMPACT.equals(args[OPTION_INDEX]);
    }

    /**
     * Reads a whole-number argument.
     *
     * @param args the command-line arguments
     * @param index the argument's position
     * @param defaultValue the value used when the argument was not typed
     * @return the number
     * @throws IllegalArgumentException if the argument is not a whole number
     */
    public static int intArgument(String[] args, int index, int defaultValue) {
        if (args.length <= index) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(args[index]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(args[0] + " argument " + index
                    + " must be a whole number, but is '" + args[index] + "'");
        }
    }
}
