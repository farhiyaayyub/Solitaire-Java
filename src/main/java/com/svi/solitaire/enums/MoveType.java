package com.svi.solitaire.enums;

/**
 * The seven kinds of moves in Klondike, each with the kind of pile it takes cards from and the
 * kind of pile it puts them on.
 *
 * @author Farhiya Ayyub
 */
public enum MoveType {
    TABLEAU_TO_TABLEAU(PileType.TABLEAU, PileType.TABLEAU),
    TABLEAU_TO_FOUNDATION(PileType.TABLEAU, PileType.FOUNDATION),
    WASTE_TO_TABLEAU(PileType.WASTE, PileType.TABLEAU),
    WASTE_TO_FOUNDATION(PileType.WASTE, PileType.FOUNDATION),
    FOUNDATION_TO_TABLEAU(PileType.FOUNDATION, PileType.TABLEAU),
    DRAW(PileType.STOCK, PileType.WASTE),
    RECYCLE(PileType.WASTE, PileType.STOCK);

    private final PileType from;
    private final PileType to;

    MoveType(PileType from, PileType to) {
        this.from = from;
        this.to = to;
    }

    public PileType getFrom() {
        return from;
    }

    public PileType getTo() {
        return to;
    }
}
