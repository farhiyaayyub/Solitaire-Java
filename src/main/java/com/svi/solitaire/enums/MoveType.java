package com.svi.solitaire.enums;

/**
 * The seven kinds of moves in Klondike, each with the kinds of pile it connects and how many
 * cards it may move.
 *
 * @author Farhiya Ayyub
 */
public enum MoveType {
    TABLEAU_TO_TABLEAU(PileType.TABLEAU, PileType.TABLEAU, CardCount.RUN),
    TABLEAU_TO_FOUNDATION(PileType.TABLEAU, PileType.FOUNDATION, CardCount.ONE),
    WASTE_TO_TABLEAU(PileType.WASTE, PileType.TABLEAU, CardCount.ONE),
    WASTE_TO_FOUNDATION(PileType.WASTE, PileType.FOUNDATION, CardCount.ONE),
    FOUNDATION_TO_TABLEAU(PileType.FOUNDATION, PileType.TABLEAU, CardCount.ONE),
    DRAW(PileType.STOCK, PileType.WASTE, CardCount.DRAW_MODE),
    RECYCLE(PileType.WASTE, PileType.STOCK, CardCount.ALL);

    /** How many cards a move of this type may carry. */
    public enum CardCount {
        ONE,
        RUN,
        DRAW_MODE,
        ALL
    }

    private final PileType from;
    private final PileType to;
    private final CardCount cardCount;

    MoveType(PileType from, PileType to, CardCount cardCount) {
        this.from = from;
        this.to = to;
        this.cardCount = cardCount;
    }

    public PileType getFrom() {
        return from;
    }

    public PileType getTo() {
        return to;
    }

    public CardCount getCardCount() {
        return cardCount;
    }
}
