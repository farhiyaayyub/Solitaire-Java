package com.svi.solitaire.move;

import com.svi.solitaire.enums.PileType;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.pile.CardPile;
import com.svi.solitaire.pile.TableauPile;

/**
 * Checks if a move follows the Klondike rules, without changing the board.
 *
 * @author Farhiya Ayyub
 */
public final class MoveValidator {

    public boolean isLegal(GameState board, Move move) {
        if (move == null || move.count() < 1) {
            return false;
        }
        return switch (move.type()) {
            case DRAW -> isLegalDraw(board, move);
            case RECYCLE -> move.count() == 1 && board.getStock().isEmpty()
                    && !board.getWaste().isEmpty();
            case TABLEAU_TO_TABLEAU -> isLegalTableauTransfer(board, move);
            case TABLEAU_TO_FOUNDATION, WASTE_TO_TABLEAU, WASTE_TO_FOUNDATION,
                    FOUNDATION_TO_TABLEAU -> isLegalSingleCardMove(board, move);
        };
    }

    private boolean isLegalDraw(GameState board, Move move) {
        int stockSize = board.getStock().size();
        return stockSize > 0
                && move.count() == Math.min(board.getDrawMode().getCardCount(), stockSize);
    }

    private boolean isLegalTableauTransfer(GameState board, Move move) {
        if (!isValid(move.from()) || !isValid(move.to()) || move.from().equals(move.to())) {
            return false;
        }
        TableauPile sourceColumn = board.getTableau().get(move.from().index());
        TableauPile destinationColumn = board.getTableau().get(move.to().index());
        return sourceColumn.isValidSequence(move.count())
                && destinationColumn.accepts(sourceColumn.getSequenceStart(move.count()));
    }

    private boolean isLegalSingleCardMove(GameState board, Move move) {
        if (move.count() != 1 || !isValid(move.from()) || !isValid(move.to())) {
            return false;
        }
        CardPile source = board.sourcePile(move);
        return !source.isEmpty() && board.destinationPile(move).accepts(source.getTop());
    }

    private boolean isValid(Move.PileRef pile) {
        int count = 1;
        if (pile.type() == PileType.TABLEAU) {
            count = GameState.TABLEAU_COLUMNS;
        } else if (pile.type() == PileType.FOUNDATION) {
            count = Suit.FOUNDATION_COUNT;
        }
        return pile.index() >= 0 && pile.index() < count;
    }
}
