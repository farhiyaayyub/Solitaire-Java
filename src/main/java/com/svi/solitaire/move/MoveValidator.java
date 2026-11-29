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

    /**
     * Checks the rule for the move's type: draw, recycle, column-to-column, or a one-card move.
     *
     * @param board the board the move would be played on
     * @param move the move to check
     * @return true only if the move is allowed on the board
     */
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

    /** A draw turns exactly the draw mode's count, or fewer if the stock has fewer left. */
    private boolean isLegalDraw(GameState board, Move move) {
        int stockSize = board.getStock().size();
        return stockSize > 0
                && move.count() == Math.min(board.getDrawMode().getCardCount(), stockSize);
    }

    /**
     * A column-to-column move needs two different columns, a valid run, and a destination that
     * accepts the lowest card of the run.
     */
    private boolean isLegalTableauTransfer(GameState board, Move move) {
        if (!isValid(move.from()) || !isValid(move.to()) || move.from().equals(move.to())) {
            return false;
        }
        TableauPile sourceColumn = board.getTableau().get(move.from().index());
        TableauPile destinationColumn = board.getTableau().get(move.to().index());
        return sourceColumn.isValidSequence(move.count())
                && destinationColumn.accepts(sourceColumn.getSequenceStart(move.count()));
    }

    /**
     * A one-card move needs exactly 1 card, existing piles, a non-empty source, and a destination
     * that accepts the source's top card.
     */
    private boolean isLegalSingleCardMove(GameState board, Move move) {
        if (move.count() != 1 || !isValid(move.from()) || !isValid(move.to())) {
            return false;
        }
        CardPile source = board.sourcePile(move);
        return !source.isEmpty() && board.destinationPile(move).accepts(source.getTop());
    }

    /** Checks that a column index is 0 to 6 and a foundation index is 0 to 3. */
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
