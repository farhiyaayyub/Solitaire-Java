package com.svi.solitaire.enums;

/**
 * The four card suits. Each suit has a fixed foundation index, a letter code for card files, a
 * symbol for the screen, and a color.
 *
 * @author Farhiya Ayyub
 */
public enum Suit {
    HEARTS(0, "H", "♥", true),
    DIAMONDS(1, "D", "♦", true),
    CLUBS(2, "C", "♣", false),
    SPADES(3, "S", "♠", false);

    /** One foundation per suit, so 4. */
    public static final int FOUNDATION_COUNT = 4;

    private final int index;
    private final String code;
    private final String symbol;
    private final boolean red;

    Suit(int index, String code, String symbol, boolean red) {
        this.index = index;
        this.code = code;
        this.symbol = symbol;
        this.red = red;
    }

    /**
     * Finds the suit of a foundation index.
     *
     * @param index the foundation index, 0 to 3
     * @return the suit with that index
     * @throws IllegalArgumentException if no suit has the index
     */
    public static Suit fromIndex(int index) {
        for (Suit suit : values()) {
            if (suit.index == index) {
                return suit;
            }
        }
        throw new IllegalArgumentException("No foundation with index " + index);
    }

    /**
     * Returns the fixed foundation index used in moves.
     *
     * @return 0 for Hearts, 1 for Diamonds, 2 for Clubs, 3 for Spades
     */
    public int getIndex() {
        return index;
    }

    /**
     * Returns the letter used in card files.
     *
     * @return H, D, C, or S
     */
    public String getCode() {
        return code;
    }

    /**
     * Returns the symbol printed on screen.
     *
     * @return ♥, ♦, ♣, or ♠
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * Tells the suit's color, used by the tableau rule for alternating colors.
     *
     * @return true for Hearts and Diamonds, false for Clubs and Spades
     */
    public boolean isRed() {
        return red;
    }
}
