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

    Result solve(GameState initialBoard);

    /** The outcome of one solved game. */
    record Result(GameStatus status, List<Move> moves, String detail) {
        public Result {
            Objects.requireNonNull(status, "status");
            Objects.requireNonNull(detail, "detail");
            moves = List.copyOf(moves);
        }
    }
}
