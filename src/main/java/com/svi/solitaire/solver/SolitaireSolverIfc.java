package com.svi.solitaire.solver;

import java.util.Optional;

import com.svi.solitaire.game.GameViewIfc;
import com.svi.solitaire.move.Move;

/**
 * An automatic player that picks one move at a time from what it can see of the game.
 *
 * @author Farhiya Ayyub
 */
public interface SolitaireSolverIfc {

    void startGame();

    Optional<Move> chooseMove(GameViewIfc game);
}
