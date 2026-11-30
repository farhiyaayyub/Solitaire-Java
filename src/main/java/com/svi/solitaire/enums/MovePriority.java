package com.svi.solitaire.enums;

/**
 * The order in which the computer player prefers the kinds of moves; level 1 is played first.
 *
 * @author Farhiya Ayyub
 */
public enum MovePriority {
    // No points are kept during a game, so only the order matters, not the size of a number.
    SAFE_FOUNDATION(1),
    REVEAL_CARD(2),
    WASTE_TO_TABLEAU(3),
    EMPTY_A_COLUMN(4),
    TABLEAU_TRANSFER(5),
    UNSAFE_FOUNDATION(6),
    DRAW(7),
    RECYCLE(8),
    FOUNDATION_RETURN(9),
    WHOLE_COLUMN_TO_EMPTY(10);

    private final int level;

    MovePriority(int level) {
        this.level = level;
    }

    public boolean isBetterThan(MovePriority other) {
        return level < other.level;
    }
}
