package com.svi.solitaire.pile;

import java.util.ArrayList;
import java.util.List;

import com.svi.solitaire.model.Card;

/**
 * The parent class of every pile on the board. Each kind of pile decides which cards it may give
 * and receive, so moving cards needs no check of the pile's kind.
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

    public List<Card> getTop(int count) {
        return getCards().subList(size() - count, size());
    }

    public boolean canGive(int count) {
        return count >= 1 && count <= size();
    }

    public abstract boolean canReceive(List<Card> incoming);

    public abstract CardPile copy();

    public void moveTo(CardPile destination, int count) {
        if (!canGive(count) || !destination.canReceive(getTop(count))) {
            throw new IllegalArgumentException("These piles cannot exchange " + count + " cards");
        }
        List<Card> top = cards.subList(size() - count, size());
        List<Card> moving = new ArrayList<>(top);
        top.clear();
        onTopRemoved();
        destination.receive(moving);
    }

    protected void receive(List<Card> incoming) {
        cards.addAll(incoming);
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
