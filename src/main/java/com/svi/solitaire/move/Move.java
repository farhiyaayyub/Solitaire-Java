package com.svi.solitaire.move;

import java.util.Objects;

import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.enums.PileType;
import com.svi.solitaire.enums.Suit;

/**
 * One move in the game: its type, the pile the cards come from, the pile they go to, and how many
 * cards move.
 *
 * @author Farhiya Ayyub
 */
public record Move(MoveType type, PileRef from, PileRef to, int count) {

    /** One pile on the board: its kind and, for a column or a foundation, its index. */
    public record PileRef(PileType type, int index) {
        static final PileRef STOCK = new PileRef(PileType.STOCK, 0);
        static final PileRef WASTE = new PileRef(PileType.WASTE, 0);

        static PileRef column(int column) {
            return new PileRef(PileType.TABLEAU, column);
        }

        static PileRef foundation(Suit suit) {
            return new PileRef(PileType.FOUNDATION, suit.getIndex());
        }
    }

    public Move {
        Objects.requireNonNull(type, "type");
        if (from.type() != type.getFrom() || to.type() != type.getTo()) {
            throw new IllegalArgumentException("Piles do not match the move type " + type);
        }
    }

    public static Move tableauToTableau(int fromColumn, int toColumn, int count) {
        return new Move(MoveType.TABLEAU_TO_TABLEAU, PileRef.column(fromColumn),
                PileRef.column(toColumn), count);
    }

    public static Move tableauToFoundation(int fromColumn, Suit suit) {
        return new Move(MoveType.TABLEAU_TO_FOUNDATION, PileRef.column(fromColumn),
                PileRef.foundation(suit), 1);
    }

    public static Move wasteToTableau(int toColumn) {
        return new Move(MoveType.WASTE_TO_TABLEAU, PileRef.WASTE, PileRef.column(toColumn), 1);
    }

    public static Move wasteToFoundation(Suit suit) {
        return new Move(MoveType.WASTE_TO_FOUNDATION, PileRef.WASTE, PileRef.foundation(suit), 1);
    }

    public static Move foundationToTableau(Suit suit, int toColumn) {
        return new Move(MoveType.FOUNDATION_TO_TABLEAU, PileRef.foundation(suit),
                PileRef.column(toColumn), 1);
    }

    public static Move draw(int count) {
        return new Move(MoveType.DRAW, PileRef.STOCK, PileRef.WASTE, count);
    }

    public static Move recycle(int wasteSize) {
        return new Move(MoveType.RECYCLE, PileRef.WASTE, PileRef.STOCK, wasteSize);
    }
}
