package com.svi.solitaire.pile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.model.Card;

class PileTest {
    private static final Card BLACK_TEN = new Card(Suit.SPADES, Rank.TEN).faceUp();
    private static final Card RED_NINE = new Card(Suit.HEARTS, Rank.NINE).faceUp();
    private static final Card BLACK_NINE = new Card(Suit.CLUBS, Rank.NINE).faceUp();

    @Test
    void emptyColumnAcceptsOnlyAKing() {
        // Arrange
        TableauPile empty = new TableauPile(0, List.of());

        // Act and Assert
        assertTrue(empty.accepts(new Card(Suit.CLUBS, Rank.KING).faceUp()));
        assertFalse(empty.accepts(RED_NINE));
    }

    @Test
    void columnAcceptsOneRankLowerOfTheOtherColor() {
        // Arrange
        TableauPile column = new TableauPile(0, List.of(BLACK_TEN));

        // Act and Assert
        assertTrue(column.accepts(RED_NINE));
        assertFalse(column.accepts(BLACK_NINE));
    }

    @Test
    void dealtColumnShowsOnlyItsTopCard() {
        // Arrange and Act
        TableauPile column = new TableauPile(2, List.of(BLACK_NINE, BLACK_TEN, RED_NINE));

        // Assert
        assertFalse(column.getCards().get(0).isFaceUp());
        assertFalse(column.getCards().get(1).isFaceUp());
        assertTrue(column.getTop().isFaceUp());
        assertEquals("T3", column.getName());
    }

    @Test
    void movingARunRevealsTheNewTopCard() {
        // Arrange
        Card hidden = new Card(Suit.DIAMONDS, Rank.TWO);
        TableauPile source = new TableauPile(0, List.of(hidden, RED_NINE));
        TableauPile destination = new TableauPile(1, List.of(BLACK_TEN));

        // Act
        source.moveSequenceTo(destination, 1);

        // Assert
        assertEquals(RED_NINE, destination.getTop());
        assertTrue(source.getTop().isFaceUp());
    }

    @Test
    void illegalRunIsRefused() {
        // Arrange
        TableauPile source = new TableauPile(0, List.of(BLACK_NINE));
        TableauPile destination = new TableauPile(1, List.of(BLACK_TEN));

        // Act and Assert
        assertThrows(IllegalArgumentException.class,
                () -> source.moveSequenceTo(destination, 1));
    }

    @Test
    void foundationAcceptsItsSuitFromAceUp() {
        // Arrange
        FoundationPile hearts = new FoundationPile(Suit.HEARTS);
        TableauPile column = new TableauPile(0, List.of(new Card(Suit.HEARTS, Rank.ACE)));

        // Act
        column.moveTopTo(hearts);

        // Assert
        assertEquals(1, hearts.size());
        assertTrue(hearts.accepts(new Card(Suit.HEARTS, Rank.TWO).faceUp()));
        assertFalse(hearts.accepts(new Card(Suit.SPADES, Rank.TWO).faceUp()));
    }

    @Test
    void recycledWasteIsDrawnAgainInTheSameOrder() {
        // Arrange
        List<Card> order = List.of(RED_NINE, BLACK_TEN, BLACK_NINE);
        StockPile stock = new StockPile(order);
        WastePile waste = new WastePile();
        for (int draw = 0; draw < order.size(); draw++) {
            stock.drawTo(waste);
        }

        // Act
        stock.recycle(waste);
        stock.drawTo(waste);

        // Assert
        assertEquals(order.getFirst(), waste.getTop());
        assertTrue(waste.getTop().isFaceUp());
    }
}
