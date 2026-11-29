package com.svi.solitaire.game;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.model.Card;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.pile.CardPile;
import com.svi.solitaire.pile.FoundationPile;
import com.svi.solitaire.pile.StockPile;
import com.svi.solitaire.pile.TableauPile;
import com.svi.solitaire.pile.WastePile;

/**
 * The whole board of one game: the stock, the waste, the seven tableau columns, and the four
 * foundations.
 *
 * @author Farhiya Ayyub
 */
public final class GameState {
    public static final int TABLEAU_COLUMNS = 7;

    private final DrawMode drawMode;
    private final StockPile stock;
    private final WastePile waste;
    private final List<TableauPile> tableau;
    private final Map<Suit, FoundationPile> foundations;

    private GameState(DrawMode drawMode, StockPile stock, WastePile waste,
            List<TableauPile> tableau, Map<Suit, FoundationPile> foundations) {
        this.drawMode = Objects.requireNonNull(drawMode);
        this.stock = stock;
        this.waste = waste;
        this.tableau = List.copyOf(tableau);
        this.foundations = foundations;
    }

    public static GameState deal(Deck deck, DrawMode drawMode) {
        List<TableauPile> tableau = new ArrayList<>();
        for (int column = 0; column < TABLEAU_COLUMNS; column++) {
            List<Card> columnCards = new ArrayList<>();
            for (int cardIndex = 0; cardIndex <= column; cardIndex++) {
                columnCards.add(deck.draw());
            }
            tableau.add(new TableauPile(column, columnCards));
        }
        List<Card> stockCards = new ArrayList<>();
        while (!deck.isEmpty()) {
            stockCards.add(deck.draw());
        }
        Map<Suit, FoundationPile> foundations = new EnumMap<>(Suit.class);
        for (Suit suit : Suit.values()) {
            foundations.put(suit, new FoundationPile(suit));
        }
        GameState state = new GameState(drawMode, new StockPile(stockCards), new WastePile(),
                tableau, foundations);
        state.verify();
        return state;
    }

    public DrawMode getDrawMode() {
        return drawMode;
    }

    // The real piles are returned: their cards change only through rule-checked methods.
    public StockPile getStock() {
        return stock;
    }

    public WastePile getWaste() {
        return waste;
    }

    public List<TableauPile> getTableau() {
        return tableau;
    }

    public FoundationPile getFoundation(Suit suit) {
        return foundations.get(suit);
    }

    public CardPile sourcePile(Move move) {
        return pile(move.from());
    }

    public CardPile destinationPile(Move move) {
        return pile(move.to());
    }

    private CardPile pile(Move.PileRef ref) {
        return switch (ref.type()) {
            case STOCK -> stock;
            case WASTE -> waste;
            case TABLEAU -> tableau.get(ref.index());
            case FOUNDATION -> getFoundation(Suit.fromIndex(ref.index()));
        };
    }

    public boolean isWon() {
        // verify() keeps exactly 52 cards on the board, so 52 on the foundations means won.
        int onFoundations = foundations.values().stream().mapToInt(CardPile::size).sum();
        return onFoundations == Deck.CARD_COUNT;
    }

    public GameState copy() {
        List<TableauPile> tableauCopy = new ArrayList<>();
        for (TableauPile pile : tableau) {
            tableauCopy.add(pile.copy());
        }
        Map<Suit, FoundationPile> foundationsCopy = new EnumMap<>(Suit.class);
        for (Suit suit : Suit.values()) {
            foundationsCopy.put(suit, getFoundation(suit).copy());
        }
        return new GameState(drawMode, stock.copy(), waste.copy(), tableauCopy, foundationsCopy);
    }

    public void verify() {
        List<Card> allCards = new ArrayList<>(stock.getCards());
        allCards.addAll(waste.getCards());
        tableau.forEach(pile -> allCards.addAll(pile.getCards()));
        foundations.values().forEach(pile -> allCards.addAll(pile.getCards()));
        if (allCards.size() != Deck.CARD_COUNT
                || new HashSet<>(allCards).size() != Deck.CARD_COUNT) {
            throw new IllegalStateException("Card conservation violated");
        }
    }
}
