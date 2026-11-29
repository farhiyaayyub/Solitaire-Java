package com.svi.solitaire.enums;

/**
 * The possible states of a game: still running, won, stuck, or stopped at the move limit.
 *
 * @author Farhiya Ayyub
 */
public enum GameStatus {
    /** The game has not ended yet. */
    RUNNING("In progress"),
    /** All 52 cards are on the foundations. */
    WON("Won - all 52 cards completed"),
    /** Every legal move leads back to a position the solver has already reached. */
    STUCK("Not solved - no new move to try"),
    /** The solver reached its move limit before winning or getting stuck. */
    LIMIT_REACHED("Not solved - move limit reached");

    private final String description;

    GameStatus(String description) {
        this.description = description;
    }

    /**
     * Returns the status in words for the screen.
     *
     * @return a text such as "Won - all 52 cards completed"
     */
    public String getDescription() {
        return description;
    }
}
