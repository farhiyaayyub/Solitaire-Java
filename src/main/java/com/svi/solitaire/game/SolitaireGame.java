package com.svi.solitaire.game;

import java.util.Objects;

import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.move.MoveValidator;

/**
 * The game engine.
 *
 * @author Farhiya Ayyub
 */
public final class SolitaireGame {
    private static final MoveValidator VALIDATOR = new MoveValidator();

    private final GameState state;
    private int moves;
    private GameStatus status = GameStatus.RUNNING;

    public SolitaireGame(GameState state) {
        state.verify();
        this.state = state.copy();
        if (this.state.isWon()) {
            status = GameStatus.WON;
        }
    }

    public GameState getState() {
        return state.copy();
    }

    public int getMoves() {
        return moves;
    }

    public GameStatus getStatus() {
        return status;
    }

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

    public static void apply(GameState board, Move move) {
        if (!VALIDATOR.isLegal(board, move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        applyLegalMove(board, move);
    }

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
