package com.svi.solitaire.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;

class DeckTest {

    @Test
    void standardDeckHas52DifferentCards() {
        // Arrange
        Deck deck = new Deck();

        // Act
        List<Card> cards = deck.getDrawOrder();

        // Assert
        assertEquals(Deck.CARD_COUNT, cards.size());
        assertEquals(Deck.CARD_COUNT, new HashSet<>(cards).size());
    }

    @Test
    void drawTakesCardsInDrawOrderUntilEmpty() {
        // Arrange
        Deck deck = new Deck();
        List<Card> order = deck.getDrawOrder();

        // Act
        Card first = deck.draw();
        for (int index = 1; index < Deck.CARD_COUNT; index++) {
            deck.draw();
        }

        // Assert
        assertEquals(order.getFirst(), first);
        assertTrue(deck.isEmpty());
        assertThrows(IllegalStateException.class, deck::draw);
    }

    @Test
    void duplicateCardIsRejected() {
        // Arrange
        List<Card> cards = new ArrayList<>(new Deck().getDrawOrder());
        cards.set(1, cards.getFirst());

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> new Deck(cards));
    }

    @Test
    void deckWithoutExactly52CardsIsRejected() {
        // Arrange
        List<Card> cards = List.of(new Card(Suit.HEARTS, Rank.ACE));

        // Act and Assert
        assertThrows(IllegalArgumentException.class, () -> new Deck(cards));
    }

    @Test
    void turningACardOverGivesANewCardAndKeepsTheOriginal() {
        // Arrange
        Card faceDown = new Card(Suit.SPADES, Rank.KING);

        // Act
        Card faceUp = faceDown.faceUp();

        // Assert
        assertFalse(faceDown.isFaceUp());
        assertTrue(faceUp.isFaceUp());
        assertEquals(faceDown, faceUp);
        assertEquals("[S-K]", faceUp.toString());
        assertEquals("[XX]", faceDown.toString());
    }
}
