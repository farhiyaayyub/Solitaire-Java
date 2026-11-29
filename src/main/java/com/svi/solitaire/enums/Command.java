package com.svi.solitaire.enums;

import java.util.Arrays;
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

    public static final int OPTION_INDEX = 1;
    public static final int MOVES_INDEX = 2;
    public static final String USAGE = """
            Commands:
              shuffle | menu        Interactive setup (standard deck or card file).
              validate <card-file>  Check a deck file without starting a game.
              guaranteed [--compact|--verbose]
              random [--compact|--verbose [moves]]
              simulate [count [moves]]
              compare [count [moves]]
              manual
              help
            Options for any command:
              --draw3     Draw 3 instead of Draw 1 (random, simulate, compare, manual)
              --no-color  Plain text without color codes, for saving output to a file""";
    public static final String NO_COLOR = "--no-color";
    public static final String DRAW_THREE = "--draw3";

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
     * Removes the --draw3 and --no-color flags, which may stand anywhere.
     *
     * @param args the command-line arguments
     * @return the other arguments, in order
     */
    public static String[] withoutFlags(String[] args) {
        return Arrays.stream(args)
                .filter(arg -> !NO_COLOR.equals(arg) && !DRAW_THREE.equals(arg))
                .toArray(String[]::new);
    }

    public static boolean hasFlag(String[] args, String flag) {
        return Arrays.asList(args).contains(flag);
    }

    /**
     * Returns the draw mode asked for with --draw3.
     *
     * @param args the command-line arguments, flags included
     * @return Draw 3 with --draw3, otherwise Draw 1
     * @throws IllegalArgumentException if --draw3 is given to a command that does not deal
     */
    public DrawMode drawMode(String[] args) {
        if (!hasFlag(args, DRAW_THREE)) {
            return DrawMode.ONE;
        }
        if (this != RANDOM && this != SIMULATE && this != COMPARE && this != MANUAL) {
            throw new IllegalArgumentException(
                    "--draw3 does not apply to " + names.getFirst() + HELP_HINT);
        }
        return DrawMode.THREE;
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
