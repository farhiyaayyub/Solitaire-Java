package com.svi.solitaire.move;

import java.util.ArrayList;
import java.util.List;

import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;

/**
 * Finds every legal move on a board by building every possible move and keeping only the legal
 * ones.
 *
 * @author Farhiya Ayyub
 */
public final class MoveGenerator {
    private final MoveValidator validator = new MoveValidator();

    public List<Move> generate(GameState state) {
        // The order is fixed so the solver breaks ties the same way and replays a deal identically.
        List<Move> candidates = new ArrayList<>();
        for (int from = 0; from < GameState.TABLEAU_COLUMNS; from++) {
            addColumnMoves(from, state.getTableau().get(from).size(), candidates);
        }
        for (int to = 0; to < GameState.TABLEAU_COLUMNS; to++) {
            candidates.add(Move.wasteToTableau(to));
        }
        for (Suit suit : Suit.values()) {
            addFoundationMoves(suit, candidates);
        }
        int drawMode = state.getDrawMode().getCardCount();
        candidates.add(Move.draw(Math.min(drawMode, state.getStock().size())));
        candidates.add(Move.recycle(state.getWaste().size()));
        return candidates.stream().filter(move -> validator.isLegal(state, move)).toList();
    }

    private static void addColumnMoves(int from, int columnSize, List<Move> candidates) {
        for (int to = 0; to < GameState.TABLEAU_COLUMNS; to++) {
            for (int count = 1; count <= columnSize; count++) {
                candidates.add(Move.tableauToTableau(from, to, count));
            }
        }
        for (Suit suit : Suit.values()) {
            candidates.add(Move.tableauToFoundation(from, suit));
        }
    }

    private static void addFoundationMoves(Suit suit, List<Move> candidates) {
        candidates.add(Move.wasteToFoundation(suit));
        for (int to = 0; to < GameState.TABLEAU_COLUMNS; to++) {
            candidates.add(Move.foundationToTableau(suit, to));
        }
    }
}
