package com.svi.solitaire.pile;

import java.util.ArrayList;
import java.util.List;

import com.svi.solitaire.model.Card;

/**
 * The parent class of every pile on the board.
 *
 * @author Farhiya Ayyub
 */
public abstract class CardPile {
    private final List<Card> cards = new ArrayList<>();

    public int size() {
        return cards.size();
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public List<Card> getCards() {
        return List.copyOf(cards);
    }

    public Card getTop() {
        return cards.getLast();
    }

    /**
     * Tells whether this pile's rule allows the card to be placed on top.
     *
     * @param card the card to check
     * @return true if the card may be placed here
     */
    public abstract boolean accepts(Card card);

    /** @return the copy */
    public abstract CardPile copy();

    public abstract String getName();

    /**
     * Moves the top card of this pile onto the destination if the destination accepts it.
     *
     * @param destination the pile that receives the card
     * @throws IllegalArgumentException if this pile is empty or the destination refuses the card
     */
    public void moveTopTo(CardPile destination) {
        if (isEmpty() || !destination.accepts(getTop())) {
            throw new IllegalArgumentException("Pile does not accept this card");
        }
        destination.addToTop(takeTop());
    }

    protected Card takeTop() {
        Card removed = cards.removeLast();
        onTopRemoved();
        return removed;
    }

    protected List<Card> removeTopCards(int count) {
        List<Card> top = cards.subList(size() - count, size());
        List<Card> removed = new ArrayList<>(top);
        top.clear();
        onTopRemoved();
        return removed;
    }

    protected void addToTop(Card card) {
        cards.add(card);
    }

    protected void revealTop() {
        if (!isEmpty()) {
            cards.set(size() - 1, getTop().faceUp());
        }
    }

    protected void onTopRemoved() {
        // Most piles do nothing when their top card leaves.
    }

    protected <T extends CardPile> T copyCardsInto(T target) {
        cards.forEach(target::addToTop);
        return target;
    }
}
