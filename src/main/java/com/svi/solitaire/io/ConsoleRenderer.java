package com.svi.solitaire.io;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.enums.PileType;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.game.SimulationRunner.Tally;
import com.svi.solitaire.game.SolitaireGame;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.pile.CardPile;
import com.svi.solitaire.shuffle.ShuffleConfiguration;

/**
 * Prints everything the player sees: the board (through BoardRenderer), the moves, the results, and
 * the simulation reports.
 *
 * @author Farhiya Ayyub
 */
public final class ConsoleRenderer {
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    private final PrintStream out;
    private final BoardRenderer boardRenderer;

    public ConsoleRenderer(PrintStream out) {
        this.out = Objects.requireNonNull(out);
        this.boardRenderer = new BoardRenderer(out);
    }

    public void heading(String title) {
        out.println("\n" + title);
    }

    public void render(SolitaireGame game) {
        boardRenderer.render(game);
    }

    public void showMoves(List<Move> moves, GameState board) {
        BoardRenderer.section(out, "LEGAL MOVES");
        if (moves.isEmpty()) {
            out.println("  No legal moves available. Game ended.");
            return;
        }
        for (int index = 0; index < moves.size(); index++) {
            out.printf("  [%2d] %s%n", index + 1, describeMove(moves.get(index), board));
        }
    }

    public void playing(ShuffleConfiguration configuration, DrawMode drawMode) {
        out.println("\nShuffle: " + configuration.getDescription());
        out.println("Playing... (Draw " + drawMode.getCardCount() + ")");
    }

    public void nextMove(Move move, GameState board) {
        out.println("\nNext move: " + ConsoleColor.YELLOW.paint(describeMove(move, board)));
    }

    public void resultDetail(String detail) {
        out.println("  Result: " + detail);
    }

    public void simulationGame(int gameNumber, GameStatus status, int moves) {
        out.printf(Locale.ROOT, "Game %d | %s | Moves: %d%n", gameNumber,
                status.getDescription(), moves);
    }

    public void simulationSummary(Tally tally, long elapsedNanos) {
        int count = tally.games();
        BoardRenderer.section(out, "RESULTS");
        out.printf(Locale.ROOT, "  Games: %d | Won: %d | Not solved: %d%n", count, tally.won(),
                count - tally.won());
        out.printf(Locale.ROOT, "  Limit reached: %d | No new moves: %d | Win rate: %.2f%%%n",
                tally.limited(), tally.stuck(), 100.0 * tally.won() / count);
        out.printf(Locale.ROOT, "  Average moves: %.2f%n", (double) tally.totalMoves() / count);
        out.printf(Locale.ROOT, "  Elapsed: %.1f seconds%n", elapsedNanos / NANOS_PER_SECOND);
    }

    private String describeMove(Move move, GameState board) {
        if (move.type() == MoveType.DRAW) {
            return "Draw " + cardCount(move.count()) + " from the stock to the waste.";
        }
        if (move.type() == MoveType.RECYCLE) {
            return "Return the waste cards to the stock.";
        }
        CardPile from = board.sourcePile(move);
        CardPile to = board.destinationPile(move);
        String cards = from.getCards().get(from.size() - move.count()).toString();
        if (move.count() > 1) {
            cards += " and the " + cardCount(move.count() - 1) + " on it";
        }
        String landing = "";
        if (move.to().type() == PileType.TABLEAU && to.isEmpty()) {
            landing = " (empty)";
        } else if (move.to().type() == PileType.TABLEAU) {
            landing = ", onto " + to.getTop();
        }
        return "Move " + cards + " from " + from.getName() + " to " + to.getName() + landing + ".";
    }

    private static String cardCount(int count) {
        if (count == 1) {
            return "1 card";
        }
        return count + " cards";
    }
}
