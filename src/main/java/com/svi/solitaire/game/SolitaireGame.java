package com.svi.solitaire.game;

import java.util.Objects;

import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.move.MoveValidator;

/**
 * The game engine. It keeps the board, plays a move only if MoveValidator says it is legal,
 * counts the moves, and checks for a win.
 *
 * @author Farhiya Ayyub
 */
public final class SolitaireGame {
    private static final MoveValidator VALIDATOR = new MoveValidator();

    private final GameState state;
    private int moves;
    private GameStatus status = GameStatus.RUNNING;

    /**
     * Starts a game from a private copy of the board, so outside changes cannot affect it.
     *
     * @param state the starting board
     * @throws IllegalStateException if the board does not hold 52 different cards
     */
    public SolitaireGame(GameState state) {
        state.verify();
        this.state = state.copy();
        if (this.state.isWon()) {
            status = GameStatus.WON;
        }
    }

    /**
     * Returns a copy of the board, so other classes can read it but cannot change the game.
     *
     * @return a copy of the current board
     */
    public GameState getState() {
        return state.copy();
    }

    /**
     * Returns how many moves have been played. Rejected moves are not counted.
     *
     * @return the move count
     */
    public int getMoves() {
        return moves;
    }

    /**
     * Returns the current status.
     *
     * @return RUNNING, WON, STUCK, or LIMIT_REACHED
     */
    public GameStatus getStatus() {
        return status;
    }

    /**
     * Saves how the game ended. A complete board is always saved as WON.
     *
     * @param finalStatus the status reported by the solver
     * @throws IllegalArgumentException if WON is given for an unfinished board
     */
    public void finish(GameStatus finalStatus) {
        Objects.requireNonNull(finalStatus, "finalStatus");
        if (finalStatus == GameStatus.WON && !state.isWon()) {
            throw new IllegalArgumentException("Cannot declare an unfinished board won");
        }
        if (state.isWon()) {
            status = GameStatus.WON;
        } else {
            status = finalStatus;
        }
    }

    /**
     * Plays one legal move, checks that 52 cards remain, and counts it.
     *
     * @param move the move to play
     * @throws IllegalStateException if the move is illegal; the board is then unchanged
     */
    public void play(Move move) {
        if (!VALIDATOR.isLegal(state, move)) {
            throw new IllegalStateException("Illegal move: " + move);
        }
        applyLegalMove(state, move);
        state.verify();
        moves++;
        if (state.isWon()) {
            status = GameStatus.WON;
        }
    }

    /**
     * Checks a move and plays it on a board that is not part of a game, so no move count or
     * status is kept. The solver uses it to look one move ahead.
     *
     * @param board the board to change
     * @param move the move to play
     * @throws IllegalArgumentException if the move is illegal
     */
    public static void apply(GameState board, Move move) {
        if (!VALIDATOR.isLegal(board, move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        applyLegalMove(board, move);
    }

    /** Moves the cards for a move that is already known to be legal. */
    private static void applyLegalMove(GameState board, Move move) {
        switch (move.type()) {
            case DRAW -> {
                for (int drawIndex = 0; drawIndex < move.count(); drawIndex++) {
                    board.getStock().drawTo(board.getWaste());
                }
            }
            case RECYCLE -> board.getStock().recycle(board.getWaste());
            case TABLEAU_TO_TABLEAU -> board.getTableau().get(move.from().index())
                    .moveSequenceTo(board.getTableau().get(move.to().index()), move.count());
            case TABLEAU_TO_FOUNDATION, WASTE_TO_TABLEAU, WASTE_TO_FOUNDATION,
                    FOUNDATION_TO_TABLEAU ->
                    board.sourcePile(move).moveTopTo(board.destinationPile(move));
        }
    }
}
