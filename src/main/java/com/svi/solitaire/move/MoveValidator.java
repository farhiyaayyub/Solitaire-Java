package com.svi.solitaire.move;

import com.svi.solitaire.enums.PileType;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.pile.CardPile;

/**
 * Checks if a move follows the Klondike rules, without changing the board.
 *
 * @author Farhiya Ayyub
 */
public final class MoveValidator {

    public boolean isLegal(GameState board, Move move) {
        if (move == null || !exists(move.from()) || !exists(move.to())
                || move.from().equals(move.to())) {
            return false;
        }
        CardPile source = board.pile(move.from());
        // Each pile knows its own rule, so one check covers every kind of move.
        return hasAllowedCount(board, move, source) && source.canGive(move.count())
                && board.pile(move.to()).canReceive(source.getTop(move.count()));
    }

    private boolean hasAllowedCount(GameState board, Move move, CardPile source) {
        return switch (move.type().getCardCount()) {
            case ONE -> move.count() == 1;
            case RUN -> move.count() >= 1;
            case DRAW_MODE ->
                    move.count() == Math.min(board.getDrawMode().getCardCount(), source.size());
            case ALL -> move.count() == source.size();
        };
    }

    private boolean exists(Move.PileRef pile) {
        int pileCount = 1;
        if (pile.type() == PileType.TABLEAU) {
            pileCount = GameState.TABLEAU_COLUMNS;
        } else if (pile.type() == PileType.FOUNDATION) {
            pileCount = Suit.FOUNDATION_COUNT;
        }
        return pile.index() >= 0 && pile.index() < pileCount;
    }
}
