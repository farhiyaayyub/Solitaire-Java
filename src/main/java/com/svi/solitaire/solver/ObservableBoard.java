package com.svi.solitaire.solver;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.model.Card;

/**
 * The board as a player sees it, with face-down cards hidden.
 *
 * @author Farhiya Ayyub
 */
public record ObservableBoard(int stockSize, List<VisibleCard> waste,
        List<List<VisibleCard>> tableau, Map<Suit, Integer> foundations) {

    private static final VisibleCard HIDDEN = new VisibleCard(0, null);

    /** One card as the player sees it. */
    public record VisibleCard(int rank, Suit suit) {
        public boolean isHidden() {
            return rank == 0;
        }

        public boolean isRed() {
            return suit != null && suit.isRed();
        }
    }

    public ObservableBoard {
        waste = List.copyOf(waste);
        tableau = tableau.stream().map(List::copyOf).toList();
        foundations = Map.copyOf(foundations);
    }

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
