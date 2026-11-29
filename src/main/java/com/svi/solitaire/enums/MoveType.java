package com.svi.solitaire.enums;

/**
 * The seven kinds of moves in Klondike. The other classes use it to pick the right rule or
 * action for each move.
 *
 * @author Farhiya Ayyub
 */
public enum MoveType {
    TABLEAU_TO_TABLEAU,
    TABLEAU_TO_FOUNDATION,
    WASTE_TO_TABLEAU,
    WASTE_TO_FOUNDATION,
    FOUNDATION_TO_TABLEAU,
    DRAW,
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
