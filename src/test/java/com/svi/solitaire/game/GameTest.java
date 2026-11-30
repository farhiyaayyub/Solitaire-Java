package com.svi.solitaire.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.game.ObservableBoard.VisibleCard;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;

class GameTest {

    @Test
    void dealGivesColumnsOneToSevenCardsAnd24ToTheStock() {
        // Act
        ObservableBoard board = new SolitaireGame(new Deck(), DrawMode.ONE).getBoard();

        // Assert
        for (int column = 0; column < GameState.TABLEAU_COLUMNS; column++) {
            List<VisibleCard> cards = board.tableau().get(column);
            assertEquals(column + 1, cards.size());
            assertFalse(cards.getLast().isHidden());
        }
        assertEquals(24, board.stockSize());
        assertTrue(board.waste().isEmpty());
    }

    @Test
    void legalMoveIsPlayedAndCounted() {
        // Arrange
        SolitaireGame game = new SolitaireGame(new Deck(), DrawMode.ONE);

        // Act
        game.play(Move.draw(1));

        // Assert
        assertEquals(1, game.getMoves());
        assertEquals(1, game.getBoard().waste().size());
        assertEquals(GameStatus.RUNNING, game.getStatus());
    }

    @Test
    void illegalMoveIsRejectedAndChangesNothing() {
        // Arrange
        SolitaireGame game = new SolitaireGame(new Deck(), DrawMode.ONE);

        // Act and Assert
        assertThrows(IllegalStateException.class, () -> game.play(Move.draw(3)));
        assertThrows(IllegalStateException.class, () -> game.play(Move.recycle(1)));
        assertEquals(0, game.getMoves());
    }

    @Test
    void drawThreeTurnsThreeCards() {
        // Arrange
        SolitaireGame game = new SolitaireGame(new Deck(), DrawMode.THREE);

        // Act
        Move draw = game.getLegalMoves().stream()
                .filter(move -> move.type() == MoveType.DRAW)
                .findFirst().orElseThrow();

        // Assert
        assertEquals(3, draw.count());
    }

    @Test
    void previewDoesNotChangeTheGame() {
        // Arrange
        SolitaireGame game = new SolitaireGame(new Deck(), DrawMode.ONE);
        ObservableBoard before = game.getBoard();

        // Act
        ObservableBoard after = game.preview(Move.draw(1));

        // Assert
        assertEquals(1, after.waste().size());
        assertEquals(before, game.getBoard());
        assertEquals(0, game.getMoves());
    }

    @Test
    void unfinishedGameCannotBeDeclaredWon() {
        // Arrange
        SolitaireGame game = new SolitaireGame(new Deck(), DrawMode.ONE);

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> game.finish(GameStatus.WON));
    }
}
