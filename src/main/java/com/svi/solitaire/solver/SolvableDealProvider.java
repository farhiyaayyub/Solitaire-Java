package com.svi.solitaire.solver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.game.SolitaireGame;
import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.move.MoveGenerator;

/**
 * Creates a deal that is sure to be winnable, for the guaranteed mode, together with its winning
 * moves.
 *
 * @author Farhiya Ayyub
 */
public final class SolvableDealProvider {
    private static final int MAX_VERIFICATION_MOVES = 200;

    /** A winnable deal. */
    public record VerifiedDeal(GameState state, List<Move> solution) {
        public VerifiedDeal {
            state = state.copy();
            solution = List.copyOf(solution);
        }

        @Override
        public GameState state() {
            return state.copy();
        }
    }

    public VerifiedDeal create() {
        GameState initialBoard = GameState.deal(new Deck(ascendingDrawOrder()), DrawMode.ONE);
        GameState workingBoard = initialBoard.copy();
        List<Move> solution = new ArrayList<>();
        MoveGenerator generator = new MoveGenerator();
        while (!workingBoard.isWon()) {
            if (solution.size() >= MAX_VERIFICATION_MOVES) {
                throw new IllegalStateException("Deal verification failed");
            }
            Move move = generator.generate(workingBoard).stream()
                    .filter(candidate -> candidate.type() == MoveType.TABLEAU_TO_FOUNDATION
                            || candidate.type() == MoveType.WASTE_TO_FOUNDATION)
                    .findFirst()
                    .orElse(null);
            if (move == null && !workingBoard.getStock().isEmpty()) {
                move = Move.draw(1);
            }
            if (move == null) {
                throw new IllegalStateException("Deal verification failed");
            }
            SolitaireGame.apply(workingBoard, move);
            workingBoard.verify();
            solution.add(move);
        }
        return new VerifiedDeal(initialBoard, solution);
    }

    private static List<Card> ascendingDrawOrder() {
        List<Card> cardsByAscendingRank = new ArrayList<>();
        for (Rank rank : Rank.values()) {
            for (Suit suit : Suit.values()) {
                cardsByAscendingRank.add(new Card(suit, rank));
            }
        }
        List<Card> drawOrder = new ArrayList<>();
        int offset = 0;
        for (int columnSize = 1; columnSize <= GameState.TABLEAU_COLUMNS; columnSize++) {
            List<Card> column = new ArrayList<>(
                    cardsByAscendingRank.subList(offset, offset + columnSize));
            Collections.reverse(column);
            drawOrder.addAll(column);
            offset += columnSize;
        }
        drawOrder.addAll(cardsByAscendingRank.subList(offset, Deck.CARD_COUNT));
        return drawOrder;
    }
}
