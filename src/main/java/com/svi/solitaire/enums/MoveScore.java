package com.svi.solitaire.enums;

/**
 * The points the computer player gives each kind of move. A higher total is preferred.
 *
 * @author Farhiya Ayyub
 */
public enum MoveScore {
    /** A card that no tableau card can still need goes to its foundation. */
    SAFE_FOUNDATION(500),
    /** Added when a move uncovers a face-down card, plus 1 per card still under it. */
    REVEAL_BONUS(300),
    /** The top waste card goes to a column. */
    WASTE_TO_TABLEAU(80),
    /** A column move that empties its source column, making room for a King. */
    EMPTY_SOURCE(30),
    /** Any other column-to-column move. */
    TABLEAU_TRANSFER(20),
    /** A card that may still be needed in the tableau goes to its foundation. */
    UNSAFE_FOUNDATION(12),
    /** Turn cards from the stock, when nothing better is available. */
    DRAW(5),
    /** Turn the waste back into the stock, the last resort. */
    RECYCLE(1),
    /** Added for every card in a column move, so longer runs are preferred. */
    PER_CARD_BONUS(0.1),
    /** A card goes back from a foundation to a column, usually a step backwards. */
    FOUNDATION_RETURN(-100),
    /** A whole column moves onto an empty column, which changes nothing useful. */
    WHOLE_COLUMN_TO_EMPTY(-200);

    private final double points;

    MoveScore(double points) {
        this.points = points;
    }

    /**
     * Returns the points of this kind of move.
     *
     * @return the score
     */
    public double getPoints() {
        return points;
    }
}
