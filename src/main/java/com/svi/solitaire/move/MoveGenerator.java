package com.svi.solitaire.move;

import java.util.ArrayList;
import java.util.List;

import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;

/**
 * Finds every legal move on a board by building every possible move and keeping only the legal
 * ones. The order is fixed, so the same board always gives the same list.
 *
 * @author Farhiya Ayyub
 */
public final class MoveGenerator {
    private final MoveValidator validator = new MoveValidator();

    /**
     * Builds every candidate move (every run length between columns) and keeps the legal ones.
     *
     * @param state the board to search
     * @return all the legal moves on the board
     */
    public List<Move> generate(GameState state) {
        // The order is fixed so the solver breaks ties the same way and replays a deal identically.
        List<Move> candidates = new ArrayList<>();
        addColumnMoves(state, candidates);
        addWasteAndFoundationMoves(candidates);
        int drawMode = state.getDrawMode().getCardCount();
        candidates.add(Move.draw(Math.min(drawMode, state.getStock().size())));
        candidates.add(Move.recycle());
        return candidates.stream().filter(move -> validator.isLegal(state, move)).toList();
    }

    /** Adds every run between two columns and every column-to-foundation move. */
    private static void addColumnMoves(GameState state, List<Move> candidates) {
        for (int from = 0; from < GameState.TABLEAU_COLUMNS; from++) {
            int columnSize = state.getTableau().get(from).size();
            for (int to = 0; to < GameState.TABLEAU_COLUMNS; to++) {
                for (int count = 1; count <= columnSize; count++) {
                    candidates.add(Move.tableauToTableau(from, to, count));
                }
            }
        }
        for (int from = 0; from < GameState.TABLEAU_COLUMNS; from++) {
            for (Suit suit : Suit.values()) {
                candidates.add(Move.tableauToFoundation(from, suit));
            }
        }
    }

    /** Adds every move from the waste and every move from a foundation back to a column. */
    private static void addWasteAndFoundationMoves(List<Move> candidates) {
        for (int to = 0; to < GameState.TABLEAU_COLUMNS; to++) {
            candidates.add(Move.wasteToTableau(to));
        }
        for (Suit suit : Suit.values()) {
            candidates.add(Move.wasteToFoundation(suit));
        }
        for (Suit suit : Suit.values()) {
            for (int to = 0; to < GameState.TABLEAU_COLUMNS; to++) {
                candidates.add(Move.foundationToTableau(suit, to));
            }
        }
    }
}
