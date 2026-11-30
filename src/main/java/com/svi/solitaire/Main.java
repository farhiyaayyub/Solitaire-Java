package com.svi.solitaire;

import java.io.IOException;

import com.svi.solitaire.config.Arguments;
import com.svi.solitaire.config.GameConfig;
import com.svi.solitaire.game.GameController;
import com.svi.solitaire.io.CardFileLoader;
import com.svi.solitaire.io.ConsoleMenu;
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
            GameController controller = new GameController(config, new VisibleSolver(),
                    new ConsoleRenderer(System.out));
            // With arguments the program runs as a batch; without them it asks through a menu.
            if (args.length > 0) {
                controller.run(Arguments.parse(args, config.maxGameCount()));
            } else {
                new ConsoleMenu(System.in, System.out,
                        new CardFileLoader(config.cardFilesFolder()), config.maxGameCount())
                        .playUntilQuit(controller);
            }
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
