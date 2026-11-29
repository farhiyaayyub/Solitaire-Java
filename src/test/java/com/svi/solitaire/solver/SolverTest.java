package com.svi.solitaire.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.game.SolitaireGame;
import com.svi.solitaire.io.CardFileLoader;
import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.shuffle.ShuffleConfiguration;

class SolverTest {
    private static final int MAX_MOVES = 3000;
    private static final int GAMES = 20;

    @ParameterizedTest
    @EnumSource(DrawMode.class)
    void bundledDeckIsWonInBothDrawModes(DrawMode drawMode) throws IOException {
        // Arrange
        Deck deck = new CardFileLoader(Path.of("card-files")).load(Path.of("input.txt"));
        GameState board = GameState.deal(deck, drawMode);

        // Act
        SolitaireSolverIfc.Result result = new VisibleSolver(MAX_MOVES).solve(board);

        // Assert
        assertEquals(GameStatus.WON, result.status());
    }

    @Test
    void solverNeverReturnsToAPositionItHasReached() {
        for (int game = 0; game < GAMES; game++) {
            // Arrange
            GameState board = GameState.deal(new Deck(randomOrder()), DrawMode.ONE);
            SolitaireGame replay = new SolitaireGame(board);
            Set<ObservableBoard> seen = new HashSet<>();
            seen.add(ObservableBoard.from(board));

            // Act
            SolitaireSolverIfc.Result result = new VisibleSolver(MAX_MOVES).solve(board);

            // Assert
            for (Move move : result.moves()) {
                replay.play(move);
                assertTrue(seen.add(ObservableBoard.from(replay.getState())));
            }
            assertTrue(result.status() != GameStatus.LIMIT_REACHED);
        }
    }

    @Test
    void guaranteedDealIsWonByItsSolution() {
        // Arrange
        SolvableDealProvider.VerifiedDeal deal = new SolvableDealProvider().create();
        SolitaireGame game = new SolitaireGame(deal.state());

        // Act
        deal.solution().forEach(game::play);

        // Assert
        assertEquals(GameStatus.WON, game.getStatus());
    }

    private static List<Card> randomOrder() {
        return ShuffleConfiguration.RANDOM.prepareDeck().getDrawOrder();
    }
}
