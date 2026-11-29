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
 * The automatic player.
 *
 * @author Farhiya Ayyub
 */
public final class VisibleSolver implements SolitaireSolverIfc {
    private static final String WON_DETAIL = "Auto-play won the game";

    private final int maxMoves;
    private final MoveGenerator generator = new MoveGenerator();

    public VisibleSolver(int maxMoves) {
        if (maxMoves < 1) {
            throw new IllegalArgumentException("solver.maxMoves must be at least 1");
        }
        this.maxMoves = maxMoves;
    }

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

    private static void remember(ObservableBoard board, Set<ObservableBoard> reached,
            Set<Set<List<VisibleCard>>> layouts) {
        reached.add(board);
        // A set ignores column order: the columns are interchangeable, so moving runs between
        // empty columns is not progress.
        layouts.add(Set.copyOf(board.tableau()));
    }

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
