package com.svi.solitaire.enums;

/**
 * The points the computer player gives each kind of move. A higher total is preferred. The
 * Scores table in README.md explains why each move gets its points.
 *
 * @author Farhiya Ayyub
 */
public enum MoveScore {
    SAFE_FOUNDATION(500),
    REVEAL_BONUS(300),
    WASTE_TO_TABLEAU(80),
    EMPTY_SOURCE(30),
    TABLEAU_TRANSFER(20),
    UNSAFE_FOUNDATION(12),
    DRAW(5),
    RECYCLE(1),
    PER_CARD_BONUS(0.1),
    FOUNDATION_RETURN(-100),
    WHOLE_COLUMN_TO_EMPTY(-200);

    private final double points;

    MoveScore(double points) {
        this.points = points;
    }

    public double getPoints() {
        return points;
    }
}
