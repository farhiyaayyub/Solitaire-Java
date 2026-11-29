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
 * foundations. It deals a new board, copies it, checks for a win, and checks that no card is
 * lost.
 *
 * @author Farhiya Ayyub
 */
public final class GameState {
    /** Klondike has 7 tableau columns. */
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

    /**
     * Deals a new board: 1 card to column 1, 2 cards to column 2, and so on up to 7, with only
     * the top card of each column face up. The other 24 cards go to the stock.
     *
     * @param deck the deck to deal from; it is emptied
     * @param drawMode how many cards one draw turns over
     * @return the new board
     * @throws IllegalStateException if the deal does not hold 52 different cards
     */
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

    /**
     * Returns the draw mode of this game.
     *
     * @return Draw 1 or Draw 3
     */
    public DrawMode getDrawMode() {
        return drawMode;
    }

    /**
     * Returns the stock. Its cards change only through rule-checked pile methods.
     *
     * @return the stock pile of this board
     */
    public StockPile getStock() {
        return stock;
    }

    /**
     * Returns the waste. Its cards change only through rule-checked pile methods.
     *
     * @return the waste pile of this board
     */
    public WastePile getWaste() {
        return waste;
    }

    /**
     * Returns the seven tableau columns.
     *
     * @return an unmodifiable list, index 0 (T1) to 6 (T7)
     */
    public List<TableauPile> getTableau() {
        return tableau;
    }

    /**
     * Returns the foundation pile of a suit.
     *
     * @param suit the foundation's suit
     * @return the foundation pile
     */
    public FoundationPile getFoundation(Suit suit) {
        return foundations.get(suit);
    }

    /**
     * Returns the pile a move takes cards from.
     *
     * @param move the move
     * @return the stock, the waste, a column, or a foundation
     */
    public CardPile sourcePile(Move move) {
        return switch (move.type()) {
            case DRAW -> stock;
            case RECYCLE, WASTE_TO_TABLEAU, WASTE_TO_FOUNDATION -> waste;
            case TABLEAU_TO_TABLEAU, TABLEAU_TO_FOUNDATION -> tableau.get(move.source());
            case FOUNDATION_TO_TABLEAU -> getFoundation(Suit.fromIndex(move.source()));
        };
    }

    /**
     * Returns the pile a move puts cards on.
     *
     * @param move the move
     * @return the waste, the stock, a column, or a foundation
     */
    public CardPile destinationPile(Move move) {
        return switch (move.type()) {
            case DRAW -> waste;
            case RECYCLE -> stock;
            case TABLEAU_TO_TABLEAU, WASTE_TO_TABLEAU, FOUNDATION_TO_TABLEAU ->
                    tableau.get(move.destination());
            case TABLEAU_TO_FOUNDATION, WASTE_TO_FOUNDATION ->
                    getFoundation(Suit.fromIndex(move.destination()));
        };
    }

    /**
     * Tells whether the game is won.
     *
     * @return true when all 52 cards are on the foundations
     */
    public boolean isWon() {
        // verify() keeps exactly 52 cards on the board, so 52 on the foundations means won.
        int onFoundations = foundations.values().stream().mapToInt(CardPile::size).sum();
        return onFoundations == Deck.CARD_COUNT;
    }

    /**
     * Makes a full copy of the board. Moves played on the copy do not change the original.
     *
     * @return the copy
     */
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

    /**
     * Checks that the board holds exactly 52 cards and none appears twice.
     *
     * @throws IllegalStateException if a card was lost or duplicated
     */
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
