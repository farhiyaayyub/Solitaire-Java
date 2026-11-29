package com.svi.solitaire.move;

import java.util.Objects;

import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.enums.Suit;

/**
 * One move in the game: its type, where the cards come from, where they go, and how many cards
 * move. A column is given by its index (0 to 6) and a foundation by its suit's position; the
 * factory methods below fill these in, so callers never pass an unused index.
 *
 * @param type the kind of move
 * @param source the source column or foundation, or 0 when the source is the stock or waste
 * @param destination the destination column or foundation, or 0 for a draw or a recycle
 * @param count the number of cards that move
 * @author Farhiya Ayyub
 */
public record Move(MoveType type, int source, int destination, int count) {
    private static final int NO_INDEX = 0;

    /**
     * Rejects a move without a type.
     *
     * @throws NullPointerException if the type is null
     */
    public Move {
        Objects.requireNonNull(type, "type");
    }

    /**
     * Creates a move of a run of cards between two columns.
     *
     * @param fromColumn the source column, 0 to 6
     * @param toColumn the destination column, 0 to 6
     * @param count the number of cards in the run
     * @return the move
     */
    public static Move tableauToTableau(int fromColumn, int toColumn, int count) {
        return new Move(MoveType.TABLEAU_TO_TABLEAU, fromColumn, toColumn, count);
    }

    /**
     * Creates a move of a column's top card to its foundation.
     *
     * @param fromColumn the source column, 0 to 6
     * @param suit the foundation's suit
     * @return the move
     */
    public static Move tableauToFoundation(int fromColumn, Suit suit) {
        return new Move(MoveType.TABLEAU_TO_FOUNDATION, fromColumn, suit.getIndex(), 1);
    }

    /**
     * Creates a move of the top waste card to a column.
     *
     * @param toColumn the destination column, 0 to 6
     * @return the move
     */
    public static Move wasteToTableau(int toColumn) {
        return new Move(MoveType.WASTE_TO_TABLEAU, NO_INDEX, toColumn, 1);
    }

    /**
     * Creates a move of the top waste card to its foundation.
     *
     * @param suit the foundation's suit
     * @return the move
     */
    public static Move wasteToFoundation(Suit suit) {
        return new Move(MoveType.WASTE_TO_FOUNDATION, NO_INDEX, suit.getIndex(), 1);
    }

    /**
     * Creates a move of a foundation's top card back to a column.
     *
     * @param suit the foundation's suit
     * @param toColumn the destination column, 0 to 6
     * @return the move
     */
    public static Move foundationToTableau(Suit suit, int toColumn) {
        return new Move(MoveType.FOUNDATION_TO_TABLEAU, suit.getIndex(), toColumn, 1);
    }

    /**
     * Creates a draw from the stock to the waste.
     *
     * @param count the number of cards turned: the draw mode, or fewer if fewer are left
     * @return the move
     */
    public static Move draw(int count) {
        return new Move(MoveType.DRAW, NO_INDEX, NO_INDEX, count);
    }

    /**
     * Creates the move that turns the waste back into the stock.
     *
     * @return the move
     */
    public static Move recycle() {
        return new Move(MoveType.RECYCLE, NO_INDEX, NO_INDEX, 1);
    }
}
