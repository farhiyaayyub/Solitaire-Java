package com.svi.solitaire;

import java.io.IOException;

import com.svi.solitaire.config.Arguments;
import com.svi.solitaire.config.GameConfig;
import com.svi.solitaire.game.GameController;
import com.svi.solitaire.io.ConsoleRenderer;
import com.svi.solitaire.solver.VisibleSolver;

/**
 * The starting point of the program.
 *
 * @author Farhiya Ayyub
 */
public final class Main {
    private static final int EXIT_SUCCESS = 0;
    private static final int EXIT_FAILURE = 1;
    private static final int EXIT_INVALID_INPUT = 2;

    private Main() {
    }

    public static void main(String[] args) {
        int exitCode = EXIT_SUCCESS;
        try {
            GameConfig config = GameConfig.load(GameConfig.DEFAULT_FILE);
            Arguments arguments = Arguments.parse(args, config.maxGameCount());
            new GameController(config, new VisibleSolver(), new ConsoleRenderer(System.out))
                    .run(arguments);
        } catch (IllegalArgumentException e) {
            exitCode = printError("Invalid input: ", e, EXIT_INVALID_INPUT);
        } catch (IOException e) {
            exitCode = printError("File error: ", e, EXIT_FAILURE);
        } catch (IllegalStateException e) {
            exitCode = printError("Game error: ", e, EXIT_FAILURE);
        }
        System.exit(exitCode);
    }

    private static int printError(String prefix, Exception e, int exitCode) {
        System.err.println(prefix + e.getMessage());
        return exitCode;
    }
}
