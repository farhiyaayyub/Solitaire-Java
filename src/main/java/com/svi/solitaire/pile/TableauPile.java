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

    public TableauPile(List<Card> dealtCards) {
        for (Card card : dealtCards) {
            addToTop(card.faceDown());
        }
        revealTop();
    }

    @Override
    public boolean canGive(int count) {
        if (!super.canGive(count)) {
            return false;
        }
        List<Card> run = getTop(count);
        for (int index = 0; index < run.size(); index++) {
            boolean breaksRun = index + 1 < run.size()
                    && !fitsBelow(run.get(index), run.get(index + 1));
            if (!run.get(index).isFaceUp() || breaksRun) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean canReceive(List<Card> incoming) {
        if (incoming.isEmpty() || !incoming.getFirst().isFaceUp()) {
            return false;
        }
        if (isEmpty()) {
            return incoming.getFirst().getRank() == Rank.KING;
        }
        return getTop().isFaceUp() && fitsBelow(getTop(), incoming.getFirst());
    }

    @Override
    public TableauPile copy() {
        return copyCardsInto(new TableauPile(List.of()));
    }

    @Override
    protected void onTopRemoved() {
        // Klondike rule: the card left on top of a column is turned face up.
        revealTop();
    }

    private static boolean fitsBelow(Card upper, Card lower) {
        return upper.getRank().getValue() == lower.getRank().getValue() + 1
                && upper.isRed() != lower.isRed();
    }
}
