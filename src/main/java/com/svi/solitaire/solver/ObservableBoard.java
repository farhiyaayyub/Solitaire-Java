package com.svi.solitaire.solver;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.model.Card;

/**
 * The board as a player sees it, with face-down cards hidden. The solver scores moves only from
 * this view, so a hidden card never changes which move it picks.
 *
 * @param stockSize the number of cards in the stock
 * @param waste the waste cards, bottom first
 * @param tableau the seven columns, bottom card first
 * @param foundations how many cards each suit's foundation holds
 * @author Farhiya Ayyub
 */
public record ObservableBoard(int stockSize, List<VisibleCard> waste,
        List<List<VisibleCard>> tableau, Map<Suit, Integer> foundations) {

    private static final VisibleCard HIDDEN = new VisibleCard(0, null);

    /**
     * One card as the player sees it.
     *
     * @param rank the rank value, or 0 if the card is face down
     * @param suit the suit, or null if the card is face down
     */
    public record VisibleCard(int rank, Suit suit) {
        /**
         * Tells whether the card is face down.
         *
         * @return true for a hidden card
         */
        public boolean isHidden() {
            return rank == 0;
        }

        /**
         * Tells whether the card is a face-up Heart or Diamond.
         *
         * @return true for a visible red card
         */
        public boolean isRed() {
            return suit != null && suit.isRed();
        }
    }

    /** Stores unmodifiable copies, so the view cannot change after it is made. */
    public ObservableBoard {
        waste = List.copyOf(waste);
        tableau = tableau.stream().map(List::copyOf).toList();
        foundations = Map.copyOf(foundations);
    }

    /**
     * Builds the player's view of a board.
     *
     * @param state the real board
     * @return the view with every face-down card hidden
     */
    public static ObservableBoard from(GameState state) {
        List<List<VisibleCard>> columns = state.getTableau().stream()
                .map(pile -> observe(pile.getCards()))
                .toList();
        Map<Suit, Integer> foundationSizes = new EnumMap<>(Suit.class);
        for (Suit suit : Suit.values()) {
            foundationSizes.put(suit, state.getFoundation(suit).size());
        }
        return new ObservableBoard(state.getStock().size(), observe(state.getWaste().getCards()),
                columns, foundationSizes);
    }

    /** Turns cards into what the player sees: rank and suit if face up, otherwise hidden. */
    private static List<VisibleCard> observe(List<Card> cards) {
        return cards.stream().map(ObservableBoard::observe).toList();
    }

    private static VisibleCard observe(Card card) {
        if (card.isFaceUp()) {
            return new VisibleCard(card.getRank().getValue(), card.getSuit());
        }
        return HIDDEN;
    }
}
