package com.svi.solitaire.solver;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.enums.MoveScore;
import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.game.SolitaireGame;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.move.MoveGenerator;
import com.svi.solitaire.solver.ObservableBoard.VisibleCard;

/**
 * The automatic player. It scores every legal move using only the face-up cards (see
 * MoveScore) and plays the best one that does not lead back to where it has already been.
 *
 * @author Farhiya Ayyub
 */
public final class VisibleSolver implements SolitaireSolverIfc {
    private static final String WON_DETAIL = "Auto-play won the game";

    private final int maxMoves;
    private final MoveGenerator generator = new MoveGenerator();

    /**
     * Creates a solver that stops a game after a fixed number of moves.
     *
     * @param maxMoves the most moves one game may use
     * @throws IllegalArgumentException if maxMoves is below 1
     */
    public VisibleSolver(int maxMoves) {
        if (maxMoves < 1) {
            throw new IllegalArgumentException("solver.maxMoves must be at least 1");
        }
        this.maxMoves = maxMoves;
    }

    /**
     * Plays a game on its own copy of the board. It remembers every visible position and every
     * column layout reached (the set of columns, with their order ignored), and skips a move
     * that leads back to a remembered position or a column move that only restores an earlier
     * layout. Only the move limit ends a long game, so the result never depends on the speed of
     * the computer.
     *
     * @param initialBoard the starting board; it is not changed
     * @return WON, STUCK when no move leads somewhere new, or LIMIT_REACHED, with the moves
     */
    @Override
    public Result solve(GameState initialBoard) {
        SolitaireGame game = new SolitaireGame(initialBoard);
        List<Move> playedMoves = new ArrayList<>();
        Set<ObservableBoard> reached = new HashSet<>();
        Set<Set<List<VisibleCard>>> layouts = new HashSet<>();
        // Remembering every position reached stops the player from carrying runs back and forth.
        remember(ObservableBoard.from(initialBoard), reached, layouts);
        while (playedMoves.size() < maxMoves) {
            GameState currentBoard = game.getState();
            if (currentBoard.isWon()) {
                return new Result(GameStatus.WON, playedMoves, WON_DETAIL);
            }
            Move move = choose(currentBoard, reached, layouts);
            if (move == null) {
                return new Result(GameStatus.STUCK, playedMoves,
                        "Stuck - every legal move leads back to an earlier position");
            }
            game.play(move);
            playedMoves.add(move);
            remember(ObservableBoard.from(game.getState()), reached, layouts);
        }
        if (game.getState().isWon()) {
            return new Result(GameStatus.WON, playedMoves, WON_DETAIL);
        }
        return new Result(GameStatus.LIMIT_REACHED, playedMoves, "Stopped - move limit reached");
    }

    /** Remembers a reached position and its column layout. */
    private static void remember(ObservableBoard board, Set<ObservableBoard> reached,
            Set<Set<List<VisibleCard>>> layouts) {
        reached.add(board);
        // A set ignores column order: the columns are interchangeable, so moving runs between
        // empty columns is not progress.
        layouts.add(Set.copyOf(board.tableau()));
    }

    /**
     * Looks one move ahead on a copy of the board, skips the moves that lead back, and returns
     * the highest-scoring remaining move, or null if none is left.
     */
    private Move choose(GameState currentBoard, Set<ObservableBoard> reached,
            Set<Set<List<VisibleCard>>> layouts) {
        ObservableBoard board = ObservableBoard.from(currentBoard);
        Move bestMove = null;
        double bestScore = -Double.MAX_VALUE;
        for (Move move : generator.generate(currentBoard)) {
            // Looking ahead only tells whether the move leads back; scores use the visible board.
            GameState next = currentBoard.copy();
            SolitaireGame.apply(next, move);
            ObservableBoard after = ObservableBoard.from(next);
            boolean oldLayout = move.type() == MoveType.TABLEAU_TO_TABLEAU
                    && layouts.contains(Set.copyOf(after.tableau()));
            if (oldLayout || reached.contains(after)) {
                continue;
            }
            double score = score(board, move);
            if (score > bestScore) {
                bestMove = move;
                bestScore = score;
            }
        }
        return bestMove;
    }

    /** Gives a move its score from MoveScore; a higher score is preferred. */
    private double score(ObservableBoard board, Move move) {
        return switch (move.type()) {
            case DRAW -> MoveScore.DRAW.getPoints();
            case RECYCLE -> MoveScore.RECYCLE.getPoints();
            case FOUNDATION_TO_TABLEAU -> MoveScore.FOUNDATION_RETURN.getPoints();
            case WASTE_TO_TABLEAU -> MoveScore.WASTE_TO_TABLEAU.getPoints();
            case WASTE_TO_FOUNDATION -> foundationScore(board, board.waste().getLast());
            case TABLEAU_TO_TABLEAU, TABLEAU_TO_FOUNDATION -> tableauMoveScore(board, move);
        };
    }

    /**
     * Scores a move that starts in a column: a bonus for uncovering a face-down card, a penalty
     * for moving a whole column onto an empty one, and a small bonus per moved card.
     */
    private double tableauMoveScore(ObservableBoard board, Move move) {
        List<VisibleCard> sourceCards = board.tableau().get(move.from().index());
        int firstMoved = sourceCards.size() - move.count();
        double revealScore = 0;
        if (firstMoved > 0 && sourceCards.get(firstMoved - 1).isHidden()) {
            revealScore = MoveScore.REVEAL_BONUS.getPoints() + firstMoved;
        }
        if (move.type() == MoveType.TABLEAU_TO_FOUNDATION) {
            return revealScore + foundationScore(board, sourceCards.get(firstMoved));
        }
        double cardBonus = move.count() * MoveScore.PER_CARD_BONUS.getPoints();
        if (firstMoved == 0) {
            if (board.tableau().get(move.to().index()).isEmpty()) {
                return MoveScore.WHOLE_COLUMN_TO_EMPTY.getPoints();
            }
            return MoveScore.EMPTY_SOURCE.getPoints() + cardBonus;
        }
        return revealScore + MoveScore.TABLEAU_TRANSFER.getPoints() + cardBonus;
    }

    /**
     * Returns the safe score if no tableau card can still need this card: it is an Ace or a 2,
     * or the opposite-color foundations are one rank lower and the same-color one two lower.
     */
    private double foundationScore(ObservableBoard board, VisibleCard card) {
        // A card is safe on its foundation once no lower card of the other color can need it.
        if (card.rank() <= Rank.TWO.getValue()) {
            return MoveScore.SAFE_FOUNDATION.getPoints();
        }
        for (Suit suit : Suit.values()) {
            int requiredRank = card.rank() - 1;
            if (suit.isRed() == card.isRed()) {
                requiredRank = card.rank() - 2;
            }
            if (suit != card.suit() && board.foundations().get(suit) < requiredRank) {
                return MoveScore.UNSAFE_FOUNDATION.getPoints();
            }
        }
        return MoveScore.SAFE_FOUNDATION.getPoints();
    }
}
