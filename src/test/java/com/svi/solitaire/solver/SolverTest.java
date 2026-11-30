package com.svi.solitaire.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.game.ObservableBoard;
import com.svi.solitaire.game.SolitaireGame;
import com.svi.solitaire.io.CardFileLoader;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.shuffle.ShuffleConfiguration;
import com.svi.solitaire.shuffle.ShuffleType;

class SolverTest {
    private static final int MAX_MOVES = 3000;
    private static final int GAMES = 20;

    private final VisibleSolver solver = new VisibleSolver();

    @ParameterizedTest
    @EnumSource(DrawMode.class)
    void bundledDeckIsWonInBothDrawModes(DrawMode drawMode) throws IOException {
        // Arrange
        Deck deck = new CardFileLoader(Path.of("card-files")).load(Path.of("input.txt"));
        SolitaireGame game = new SolitaireGame(deck, drawMode);

        // Act
        playToTheEnd(game, null);

        // Assert
        assertEquals(GameStatus.WON, game.getStatus());
    }

    @Test
    void solverNeverReturnsToAPositionItHasReached() {
        ShuffleConfiguration random = new ShuffleConfiguration(ShuffleType.RANDOM, false);
        for (int game = 0; game < GAMES; game++) {
            // Arrange
            SolitaireGame solitaire = new SolitaireGame(random.prepareDeck(new Deck()),
                    DrawMode.ONE);
            Set<ObservableBoard> seen = new HashSet<>();

            // Act
            playToTheEnd(solitaire, seen);

            // Assert
            assertEquals(solitaire.getMoves() + 1, seen.size());
            assertNotEquals(GameStatus.LIMIT_REACHED, solitaire.getStatus());
        }
    }

    @Test
    void solverDoesNotChangeTheGame() {
        // Arrange
        SolitaireGame game = new SolitaireGame(new Deck(), DrawMode.ONE);
        ObservableBoard before = game.getBoard();
        solver.startGame();

        // Act
        Optional<Move> move = solver.chooseMove(game);

        // Assert
        assertTrue(move.isPresent());
        assertEquals(before, game.getBoard());
    }

    /** Plays like GameController does, collecting every position reached when asked to. */
    private void playToTheEnd(SolitaireGame game, Set<ObservableBoard> seen) {
        solver.startGame();
        while (game.getStatus() == GameStatus.RUNNING && game.getMoves() < MAX_MOVES) {
            if (seen != null) {
                seen.add(game.getBoard());
            }
            Optional<Move> move = solver.chooseMove(game);
            move.ifPresentOrElse(game::play, () -> game.finish(GameStatus.STUCK));
        }
        if (seen != null) {
            seen.add(game.getBoard());
        }
    }
}
