package com.svi.solitaire.pile;

import java.util.List;

import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.model.Card;

/**
 * One of the seven tableau columns.
 *
 * @author Farhiya Ayyub
 */
public final class TableauPile extends CardPile {
    private final int column;

    public TableauPile(int column, List<Card> dealtCards) {
        this.column = column;
        for (Card card : dealtCards) {
            addToTop(card.faceDown());
        }
        revealTop();
    }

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

    @Override
    public TableauPile copy() {
        return copyCardsInto(new TableauPile(column, List.of()));
    }

    @Override
    public String getName() {
        return "T" + (column + 1);
    }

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

    public Card getSequenceStart(int count) {
        return getCards().get(size() - count);
    }

    public void moveSequenceTo(TableauPile destination, int count) {
        if (!isValidSequence(count) || !destination.accepts(getSequenceStart(count))) {
            throw new IllegalArgumentException("Invalid sequence of " + count + " cards");
        }
        removeTopCards(count).forEach(destination::addToTop);
    }

    @Override
    // Klondike rule: the card left on top of a column is turned face up.
    protected void onTopRemoved() {
        revealTop();
    }

    private static boolean fitsBelow(Card upper, Card lower) {
        return upper.getRank().getValue() == lower.getRank().getValue() + 1
                && upper.isRed() != lower.isRed();
    }
}
