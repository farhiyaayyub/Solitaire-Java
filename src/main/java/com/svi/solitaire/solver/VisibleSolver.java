package com.svi.solitaire.solver;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.svi.solitaire.enums.MovePriority;
import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameViewIfc;
import com.svi.solitaire.game.ObservableBoard;
import com.svi.solitaire.game.ObservableBoard.VisibleCard;
import com.svi.solitaire.move.Move;

/**
 * The automatic player. It plays the legal move with the best priority that does not lead back
 * to a position it has already reached.
 *
 * @author Farhiya Ayyub
 */
public final class VisibleSolver implements SolitaireSolverIfc {
    private final Set<ObservableBoard> reached = new HashSet<>();
    private final Set<Set<List<VisibleCard>>> layouts = new HashSet<>();

    @Override
    public void startGame() {
        reached.clear();
        layouts.clear();
    }

    @Override
    public Optional<Move> chooseMove(GameViewIfc game) {
        ObservableBoard board = game.getBoard();
        // Remembering every position reached stops the player from carrying runs back and forth.
        reached.add(board);
        layouts.add(Set.copyOf(board.tableau()));
        Move best = null;
        Ranking bestRanking = null;
        for (Move move : game.getLegalMoves()) {
            Ranking ranking = rank(board, move);
            boolean better = bestRanking == null || ranking.isBetterThan(bestRanking);
            if (better && leadsSomewhereNew(move, game.preview(move))) {
                best = move;
                bestRanking = ranking;
            }
        }
        return Optional.ofNullable(best);
    }

    private boolean leadsSomewhereNew(Move move, ObservableBoard after) {
        // A set ignores column order: the columns are interchangeable, so moving runs between
        // empty columns is not progress.
        boolean oldLayout = move.type() == MoveType.TABLEAU_TO_TABLEAU
                && layouts.contains(Set.copyOf(after.tableau()));
        return !oldLayout && !reached.contains(after);
    }

    /** A move's priority, and among moves of equal priority, how much it uncovers and moves. */
    private record Ranking(MovePriority priority, int depth, int cards) {
        boolean isBetterThan(Ranking other) {
            if (priority != other.priority) {
                return priority.isBetterThan(other.priority);
            }
            if (depth != other.depth) {
                return depth > other.depth;
            }
            return cards > other.cards;
        }
    }

    private Ranking rank(ObservableBoard board, Move move) {
        return switch (move.type()) {
            case DRAW -> new Ranking(MovePriority.DRAW, 0, 0);
            case RECYCLE -> new Ranking(MovePriority.RECYCLE, 0, 0);
            case FOUNDATION_TO_TABLEAU -> new Ranking(MovePriority.FOUNDATION_RETURN, 0, 0);
            case WASTE_TO_TABLEAU -> new Ranking(MovePriority.WASTE_TO_TABLEAU, 0, 0);
            case WASTE_TO_FOUNDATION ->
                    new Ranking(foundation(board, board.waste().getLast()), 0, 0);
            case TABLEAU_TO_TABLEAU, TABLEAU_TO_FOUNDATION -> rankColumnMove(board, move);
        };
    }

    private Ranking rankColumnMove(ObservableBoard board, Move move) {
        List<VisibleCard> column = board.tableau().get(move.from().index());
        int firstMoved = column.size() - move.count();
        // Turning over a hidden card is the most useful progress; deeper columns come first.
        boolean reveals = firstMoved > 0 && column.get(firstMoved - 1).isHidden();
        int depth = 0;
        if (reveals) {
            depth = firstMoved;
        }
        MovePriority priority = MovePriority.TABLEAU_TRANSFER;
        if (move.type() == MoveType.TABLEAU_TO_FOUNDATION) {
            priority = foundation(board, column.get(firstMoved));
        } else if (firstMoved == 0) {
            priority = emptyingPriority(board, move);
        }
        if (reveals && MovePriority.REVEAL_CARD.isBetterThan(priority)) {
            priority = MovePriority.REVEAL_CARD;
        }
        return new Ranking(priority, depth, move.count());
    }

    private MovePriority emptyingPriority(ObservableBoard board, Move move) {
        if (board.tableau().get(move.to().index()).isEmpty()) {
            return MovePriority.WHOLE_COLUMN_TO_EMPTY;
        }
        return MovePriority.EMPTY_A_COLUMN;
    }

    private MovePriority foundation(ObservableBoard board, VisibleCard card) {
        // A card is safe on its foundation once no lower card of the other color can need it.
        if (card.rank().getValue() <= Rank.TWO.getValue()) {
            return MovePriority.SAFE_FOUNDATION;
        }
        for (Suit suit : Suit.values()) {
            int needed = card.rank().getValue() - 1;
            if (suit.isRed() == card.isRed()) {
                needed = card.rank().getValue() - 2;
            }
            if (suit != card.suit() && board.foundations().get(suit) < needed) {
                return MovePriority.UNSAFE_FOUNDATION;
            }
        }
        return MovePriority.SAFE_FOUNDATION;
    }
}
