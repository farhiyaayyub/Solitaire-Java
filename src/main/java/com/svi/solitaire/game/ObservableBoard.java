package com.svi.solitaire.game;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.model.Card;

/**
 * The board as a player sees it, with face-down cards hidden. Both the computer player and the
 * screen use only this view.
 *
 * @author Farhiya Ayyub
 */
public record ObservableBoard(DrawMode drawMode, int stockSize, List<VisibleCard> waste,
        List<List<VisibleCard>> tableau, Map<Suit, Integer> foundations) {

    private static final VisibleCard HIDDEN = new VisibleCard(null, null);

    /** One card as the player sees it; a face-down card has no rank and no suit. */
    public record VisibleCard(Rank rank, Suit suit) {
        public boolean isHidden() {
            return rank == null;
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
        return new ObservableBoard(state.getDrawMode(), state.getStock().size(),
                observe(state.getWaste().getCards()), columns, foundationSizes);
    }

    private static List<VisibleCard> observe(List<Card> cards) {
        return cards.stream().map(ObservableBoard::observe).toList();
    }

    private static VisibleCard observe(Card card) {
        if (card.isFaceUp()) {
            return new VisibleCard(card.getRank(), card.getSuit());
        }
        return HIDDEN;
    }
}
