package com.svi.solitaire.enums;

/**
 * The two Klondike variations: turn one card or three cards from the stock on each draw.
 *
 * @author Farhiya Ayyub
 */
public enum DrawMode {
    ONE(1),
    THREE(3);

    private final int cardCount;

    DrawMode(int cardCount) {
        this.cardCount = cardCount;
    }

    /**
     * Returns how many cards one draw turns over.
     *
     * @return 1 or 3
     */
    public int getCardCount() {
        return cardCount;
    }
}
