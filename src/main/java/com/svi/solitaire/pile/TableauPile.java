package com.svi.solitaire.pile;

import java.util.List;

import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.model.Card;

/**
 * One of the seven tableau columns. It accepts a card one rank lower and the opposite color, and
 * can move a run of cards at once.
 *
 * @author Farhiya Ayyub
 */
public final class TableauPile extends CardPile {
    private final int column;

    /**
     * Creates a column from the dealt cards: every card is placed face down, then the top card
     * is turned face up.
     *
     * @param column the column index, 0 (T1) to 6 (T7)
     * @param dealtCards the cards dealt to this column, bottom card first
     */
    public TableauPile(int column, List<Card> dealtCards) {
        this.column = column;
        for (Card card : dealtCards) {
            addToTop(card.faceDown());
        }
        revealTop();
    }

    /**
     * Accepts a face-up King on an empty column, or a face-up card that is one rank lower and
     * the opposite color of the face-up top card, such as a red 9 on a black 10.
     *
     * @param card the card to check
     * @return true if the card may be placed here
     */
    @Override
    public boolean accepts(Card card) {
        if (card == null || !card.isFaceUp()) {
            return false;
        }
        if (isEmpty()) {
            return card.getRank() == Rank.KING;
        }
        return getTop().isFaceUp() && fitsBelow(getTop(), card);
    }

    /**
     * Returns a new column with the same index and cards.
     *
     * @return the copy
     */
    @Override
    public TableauPile copy() {
        return copyCardsInto(new TableauPile(column, List.of()));
    }

    /**
     * Returns the column's name for move sentences.
     *
     * @return "T1" to "T7"
     */
    @Override
    public String getName() {
        return "T" + (column + 1);
    }

    /**
     * Checks if the top count cards can move together: all must be face up, and each must be
     * one rank lower and the opposite color of the card under it.
     *
     * @param count the number of cards to move
     * @return true if the cards form a valid run
     */
    public boolean isValidSequence(int count) {
        if (count < 1 || count > size()) {
            return false;
        }
        List<Card> run = getCards().subList(size() - count, size());
        for (int index = 0; index < run.size(); index++) {
            if (!run.get(index).isFaceUp()) {
                return false;
            }
            if (index + 1 < run.size() && !fitsBelow(run.get(index), run.get(index + 1))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the lowest card of the top count cards, which the destination must accept.
     *
     * @param count the number of cards in the run
     * @return the first card of the run
     */
    public Card getSequenceStart(int count) {
        return getCards().get(size() - count);
    }

    /**
     * Moves the top count cards onto another column, then turns this column's new top face up.
     *
     * @param destination the column that receives the run
     * @param count the number of cards to move
     * @throws IllegalArgumentException if the cards are not a run or the destination refuses it
     */
    public void moveSequenceTo(TableauPile destination, int count) {
        if (!isValidSequence(count) || !destination.accepts(getSequenceStart(count))) {
            throw new IllegalArgumentException("Invalid sequence of " + count + " cards");
        }
        removeTopCards(count).forEach(destination::addToTop);
    }

    /** Turns the new top card face up, as the Klondike rules require. */
    @Override
    protected void onTopRemoved() {
        revealTop();
    }

    /** Returns true if the lower card can sit on the upper card: one rank lower, other color. */
    private static boolean fitsBelow(Card upper, Card lower) {
        return upper.getRank().getValue() == lower.getRank().getValue() + 1
                && upper.isRed() != lower.isRed();
    }
}
