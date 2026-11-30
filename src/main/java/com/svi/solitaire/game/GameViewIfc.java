package com.svi.solitaire.game;

import java.util.List;

import com.svi.solitaire.move.Move;

/**
 * What a player may see of a running game. The computer player gets only this view, so it can
 * never look at a face-down card or change the board itself.
 *
 * @author Farhiya Ayyub
 */
public interface GameViewIfc {

    ObservableBoard getBoard();

    List<Move> getLegalMoves();

    /**
     * Shows the board a move would lead to, without playing it.
     *
     * @param move one of the legal moves
     * @return the visible board after the move
     */
    ObservableBoard preview(Move move);
}
