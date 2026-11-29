package com.svi.solitaire.enums;

/**
 * The possible states of a game: still running, won, stuck, or stopped at the move limit.
 *
 * @author Farhiya Ayyub
 */
public enum GameStatus {
    RUNNING("In progress"),
    WON("Won - all 52 cards completed"),
    STUCK("Not solved - no new move to try"),
    LIMIT_REACHED("Not solved - move limit reached");

    private final String description;

    GameStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
