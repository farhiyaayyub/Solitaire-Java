package com.svi.solitaire.enums;

/**
 * The four card suits.
 *
 * @author Farhiya Ayyub
 */
public enum Suit {
    HEARTS(0, "H", "♥", true),
    DIAMONDS(1, "D", "♦", true),
    CLUBS(2, "C", "♣", false),
    SPADES(3, "S", "♠", false);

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

    public static Suit fromIndex(int index) {
        for (Suit suit : values()) {
            if (suit.index == index) {
                return suit;
            }
        }
        throw new IllegalArgumentException("No foundation with index " + index);
    }

    public int getIndex() {
        return index;
    }

    public String getCode() {
        return code;
    }

    public String getSymbol() {
        return symbol;
    }

    public boolean isRed() {
        return red;
    }
}
