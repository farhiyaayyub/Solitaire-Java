package com.svi.solitaire.enums;

/**
 * The 13 card ranks from Ace to King. Each rank has a number value used by the rules and a
 * symbol shown on screen.
 *
 * @author Farhiya Ayyub
 */
public enum Rank {
    ACE(1, "A"), TWO(2, "2"), THREE(3, "3"), FOUR(4, "4"), FIVE(5, "5"),
    SIX(6, "6"), SEVEN(7, "7"), EIGHT(8, "8"), NINE(9, "9"), TEN(10, "10"),
    JACK(11, "J"), QUEEN(12, "Q"), KING(13, "K");

    private final int value;
    private final String symbol;

    Rank(int value, String symbol) {
        this.value = value;
        this.symbol = symbol;
    }

    /**
     * Returns the rank as a number, used to check "one rank higher" or "one rank lower".
     *
     * @return 1 for Ace up to 13 for King
     */
    public int getValue() {
        return value;
    }

    /**
     * Returns the short text of the rank.
     *
     * @return A, 2 to 10, J, Q, or K
     */
    public String getSymbol() {
        return symbol;
    }
}
