package com.svi.solitaire.solver;

import java.util.List;
import java.util.Objects;

import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.move.Move;

/**
 * The interface for an automatic player, so GameController can use any solver in the same way.
 *
 * @author Farhiya Ayyub
 */
public interface SolitaireSolverIfc {

    /**
     * Plays a full game on a copy of the board.
     *
     * @param initialBoard the starting board; it is not changed
     * @return how the game ended, together with the moves played
     */
    Result solve(GameState initialBoard);

    /**
     * The outcome of one solved game.
     *
     * @param status the final status
     * @param moves the moves played, in order
     * @param detail a short message for the player
     */
    record Result(GameStatus status, List<Move> moves, String detail) {
        /**
         * Rejects a missing status or message, and stores an unmodifiable copy of the moves.
         *
         * @throws NullPointerException if the status or the message is null
         */
        public Result {
            Objects.requireNonNull(status, "status");
            Objects.requireNonNull(detail, "detail");
            moves = List.copyOf(moves);
        }
    }
}
