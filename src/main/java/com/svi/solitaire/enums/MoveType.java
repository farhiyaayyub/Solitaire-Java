package com.svi.solitaire.enums;

/**
 * The seven kinds of moves in Klondike. The other classes use it to pick the right rule or
 * action for each move.
 *
 * @author Farhiya Ayyub
 */
public enum MoveType {
    /** One or more face-up cards from one tableau column to another. */
    TABLEAU_TO_TABLEAU,
    /** The top card of a column to its foundation. */
    TABLEAU_TO_FOUNDATION,
    /** The top waste card to a column. */
    WASTE_TO_TABLEAU,
    /** The top waste card to its foundation. */
    WASTE_TO_FOUNDATION,
    /** The top foundation card back to a column. */
    FOUNDATION_TO_TABLEAU,
    /** Turns 1 or 3 cards (the draw mode) from the stock to the waste. */
    DRAW,
    /** Turns the whole waste back into the stock. */
    RECYCLE;

    /**
     * Tells whether this kind of move puts cards on a tableau column.
     *
     * @return true for tableau-to-tableau, waste-to-tableau, and foundation-to-tableau
     */
    public boolean endsOnTableau() {
        return this == TABLEAU_TO_TABLEAU || this == WASTE_TO_TABLEAU
                || this == FOUNDATION_TO_TABLEAU;
    }
}
