package com.svi.solitaire.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.enums.MoveType;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.move.MoveGenerator;
import com.svi.solitaire.pile.TableauPile;

class GameTest {

    @Test
    void dealGivesColumnsOneToSevenCardsAnd24ToTheStock() {
        // Arrange
        Deck deck = new Deck();

        // Act
        GameState board = GameState.deal(deck, DrawMode.ONE);

        // Assert
        for (int column = 0; column < GameState.TABLEAU_COLUMNS; column++) {
            TableauPile pile = board.getTableau().get(column);
            assertEquals(column + 1, pile.size());
            assertTrue(pile.getTop().isFaceUp());
        }
        assertEquals(24, board.getStock().size());
        assertTrue(board.getWaste().isEmpty());
        assertFalse(board.isWon());
    }

    @Test
    void legalMoveIsPlayedAndCounted() {
        // Arrange
        SolitaireGame game = new SolitaireGame(GameState.deal(new Deck(), DrawMode.ONE));

        // Act
        game.play(Move.draw(1));

        // Assert
        assertEquals(1, game.getMoves());
        assertEquals(1, game.getState().getWaste().size());
        assertEquals(GameStatus.RUNNING, game.getStatus());
    }

    @Test
    void illegalMoveIsRejectedAndChangesNothing() {
        // Arrange
        SolitaireGame game = new SolitaireGame(GameState.deal(new Deck(), DrawMode.ONE));

        // Act and Assert
        assertThrows(IllegalStateException.class, () -> game.play(Move.draw(3)));
        assertThrows(IllegalStateException.class, () -> game.play(Move.recycle()));
        assertEquals(0, game.getMoves());
    }

    @Test
    void drawThreeTurnsThreeCards() {
        // Arrange
        GameState board = GameState.deal(new Deck(), DrawMode.THREE);
        MoveGenerator generator = new MoveGenerator();

        // Act
        Move draw = generator.generate(board).stream()
                .filter(move -> move.type() == MoveType.DRAW)
                .findFirst().orElseThrow();

        // Assert
        assertEquals(3, draw.count());
    }

    @Test
    void unfinishedGameCannotBeDeclaredWon() {
        // Arrange
        SolitaireGame game = new SolitaireGame(GameState.deal(new Deck(), DrawMode.ONE));

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> game.finish(GameStatus.WON));
    }
}
