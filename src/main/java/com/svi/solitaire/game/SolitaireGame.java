package com.svi.solitaire.game;

import java.util.List;
import java.util.Objects;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.move.MoveGenerator;
import com.svi.solitaire.move.MoveValidator;

/**
 * One game of Klondike: the only board, the move count, and the status. Players and the screen
 * read it through its view; only play() changes it, and only with a legal move.
 *
 * @author Farhiya Ayyub
 */
public final class SolitaireGame implements GameViewIfc {
    private static final MoveValidator VALIDATOR = new MoveValidator();
    private static final MoveGenerator GENERATOR = new MoveGenerator();

    private final GameState board;
    private int moves;
    private GameStatus status = GameStatus.RUNNING;

    public SolitaireGame(Deck deck, DrawMode drawMode) {
        this.board = GameState.deal(deck, drawMode);
    }

    @Override
    public ObservableBoard getBoard() {
        return ObservableBoard.from(board);
    }

    @Override
    public List<Move> getLegalMoves() {
        return GENERATOR.generate(board);
    }

    @Override
    public ObservableBoard preview(Move move) {
        // The look-ahead uses a private scratch copy; the game itself keeps a single board.
        GameState next = board.copy();
        apply(next, move);
        return ObservableBoard.from(next);
    }

    public int getMoves() {
        return moves;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void play(Move move) {
        apply(board, move);
        board.verify();
        moves++;
        if (board.isWon()) {
            status = GameStatus.WON;
        }
    }

    public void finish(GameStatus finalStatus) {
        Objects.requireNonNull(finalStatus, "finalStatus");
        if (finalStatus == GameStatus.WON && !board.isWon()) {
            throw new IllegalArgumentException("Cannot declare an unfinished board won");
        }
        status = finalStatus;
    }

    private static void apply(GameState target, Move move) {
        if (!VALIDATOR.isLegal(target, move)) {
            throw new IllegalStateException("Illegal move: " + move);
        }
        target.pile(move.from()).moveTo(target.pile(move.to()), move.count());
    }
}
