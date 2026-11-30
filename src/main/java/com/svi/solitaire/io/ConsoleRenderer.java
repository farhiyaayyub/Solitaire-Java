package com.svi.solitaire.io;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.enums.PileType;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.ObservableBoard;
import com.svi.solitaire.game.ObservableBoard.VisibleCard;
import com.svi.solitaire.game.SolitaireGame;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.shuffle.ShuffleType;

/**
 * Prints everything the player sees: the board (through BoardRenderer), each move, and the
 * results of one game or of many.
 *
 * @author Farhiya Ayyub
 */
public final class ConsoleRenderer {
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    private final PrintStream out;
    private final BoardRenderer boardRenderer;

    /** The counts of a run of many games. */
    public record Summary(int games, int won, int limitReached, int stuck, long totalMoves) {
    }

    public ConsoleRenderer(PrintStream out) {
        this.out = Objects.requireNonNull(out);
        this.boardRenderer = new BoardRenderer(out);
    }

    public void playing(ShuffleType shuffle, DrawMode drawMode, int games) {
        out.printf("Klondike Solitaire | Shuffle: %s | Draw %d | Games: %d%n",
                shuffle.getStrategy().getName(), drawMode.getCardCount(), games);
    }

    public void render(SolitaireGame game) {
        boardRenderer.render(game.getBoard(), game.getMoves(), game.getStatus());
    }

    public void nextMove(Move move, ObservableBoard board) {
        out.println("\nNext move: " + describeMove(move, board));
    }

    public void result(GameStatus status) {
        out.println("\nResult: " + status.getDescription());
    }

    public void gameResult(int gameNumber, GameStatus status, int moves) {
        out.printf(Locale.ROOT, "Game %d | %s | Moves: %d%n", gameNumber,
                status.getDescription(), moves);
    }

    public void summary(Summary summary, long elapsedNanos) {
        int games = summary.games();
        out.printf(Locale.ROOT, "%nGames: %d | Won: %d | Not solved: %d%n", games, summary.won(),
                games - summary.won());
        out.printf(Locale.ROOT, "Limit reached: %d | No new moves: %d | Win rate: %.2f%%%n",
                summary.limitReached(), summary.stuck(), 100.0 * summary.won() / games);
        out.printf(Locale.ROOT, "Average moves: %.2f | Elapsed: %.1f seconds%n",
                (double) summary.totalMoves() / games, elapsedNanos / NANOS_PER_SECOND);
    }

    private String describeMove(Move move, ObservableBoard board) {
        if (move.type() == MoveType.DRAW) {
            return "Draw " + cardCount(move.count()) + " from the stock to the waste.";
        }
        if (move.type() == MoveType.RECYCLE) {
            return "Return the waste cards to the stock.";
        }
        List<VisibleCard> source = cardsOf(board, move.from());
        String cards = BoardRenderer.cardText(source.get(source.size() - move.count()));
        if (move.count() > 1) {
            cards += " and the " + cardCount(move.count() - 1) + " on it";
        }
        return "Move " + cards + " from " + BoardRenderer.pileName(move.from()) + " to "
                + BoardRenderer.pileName(move.to()) + landing(board, move) + ".";
    }

    private static String landing(ObservableBoard board, Move move) {
        if (move.to().type() != PileType.TABLEAU) {
            return "";
        }
        List<VisibleCard> column = board.tableau().get(move.to().index());
        if (column.isEmpty()) {
            return " (empty)";
        }
        return ", onto " + BoardRenderer.cardText(column.getLast());
    }

    private static List<VisibleCard> cardsOf(ObservableBoard board, Move.PileRef pile) {
        return switch (pile.type()) {
            case TABLEAU -> board.tableau().get(pile.index());
            case WASTE -> board.waste();
            case FOUNDATION -> List.of(BoardRenderer.foundationTop(board,
                    Suit.fromIndex(pile.index())));
            case STOCK -> List.of();
        };
    }

    private static String cardCount(int count) {
        if (count == 1) {
            return "1 card";
        }
        return count + " cards";
    }
}
