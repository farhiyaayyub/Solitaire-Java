package com.svi.solitaire;

import java.io.IOException;
import java.util.Scanner;

import com.svi.solitaire.config.GameConfig;
import com.svi.solitaire.enums.Command;
import com.svi.solitaire.game.GameController;
import com.svi.solitaire.io.ConsoleColor;

/**
 * The starting point of the program.
 *
 * @author Farhiya Ayyub
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        int exitCode = 0;
        try (Scanner input = new Scanner(System.in)) {
            if (Command.hasFlag(args, Command.NO_COLOR)) {
                ConsoleColor.disable();
            }
            GameConfig config = GameConfig.load(GameConfig.DEFAULT_FILE);
            String[] words = Command.withoutFlags(args);
            GameController.create(input, config, words).run(Command.parse(words), args);
        } catch (IllegalArgumentException e) {
            exitCode = printError("Invalid input: ", e, 2);
        } catch (IOException e) {
            exitCode = printError("File error: ", e, 1);
        } catch (IllegalStateException e) {
            exitCode = printError("Game error: ", e, 1);
        }
        System.exit(exitCode);
    }

    private static int printError(String prefix, Exception e, int exitCode) {
        System.err.println(ConsoleColor.RED.paint(prefix + e.getMessage()));
        return exitCode;
    }
}
