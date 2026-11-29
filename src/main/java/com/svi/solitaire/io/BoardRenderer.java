package com.svi.solitaire.io;

import java.io.PrintStream;
import java.util.List;
import java.util.Objects;

import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.game.SolitaireGame;
import com.svi.solitaire.model.Card;
import com.svi.solitaire.pile.CardPile;
import com.svi.solitaire.pile.TableauPile;

/**
 * Prints the board: the stock and the waste, the foundations, the seven columns, a legend, and
 * the move count and status.
 *
 * @author Farhiya Ayyub
 */
public final class BoardRenderer {
    private static final String EMPTY_SLOT = "[     ]";
    private static final String HIDDEN_SLOT = "[XX]";
    private static final int COLUMN_WIDTH = 9;
    private static final int FOUNDATION_WIDTH = 17;

    private final PrintStream out;

    /**
     * Creates a board renderer.
     *
     * @param out where the board is printed
     */
    public BoardRenderer(PrintStream out) {
        this.out = Objects.requireNonNull(out);
    }

    /**
     * Prints the whole board. In Draw 3 the last three waste cards are shown, top card last.
     *
     * @param game the game to show
     */
    public void render(SolitaireGame game) {
        GameState board = game.getState();
        section(out, "STOCK & WASTE");
        out.println("  Draw " + board.getDrawMode().getCardCount());
        String stock = HIDDEN_SLOT;
        if (board.getStock().isEmpty()) {
            stock = EMPTY_SLOT;
        }
        out.printf("  Stock: %s  (%d cards)    Waste: %s  (%d cards)%n", stock,
                board.getStock().size(), wasteText(board), board.getWaste().size());
        section(out, "FOUNDATIONS (Ace to King)");
        StringBuilder names = new StringBuilder("  ");
        StringBuilder tops = new StringBuilder("  ");
        for (Suit suit : Suit.values()) {
            names.append(pad(suit.getSymbol() + " " + suit.name(), FOUNDATION_WIDTH));
            tops.append(topOrEmpty(board.getFoundation(suit)));
        }
        out.println(names);
        out.println(tops);
        renderTableau(board);
        out.println("\n  " + HIDDEN_SLOT + " Face down    " + EMPTY_SLOT + " Empty pile");
        out.println("\n  Moves: " + game.getMoves() + " | " + game.getStatus().getDescription());
    }

    /**
     * Prints a section title after a blank line, indented and in cyan.
     *
     * @param out where the title is printed
     * @param title the title
     */
    static void section(PrintStream out, String title) {
        out.println("\n  " + ConsoleColor.CYAN.paint(title));
    }

    /** Prints the seven columns side by side, one row per card, bottom card first. */
    private void renderTableau(GameState board) {
        section(out, "TABLEAU");
        StringBuilder header = new StringBuilder("  ");
        for (TableauPile pile : board.getTableau()) {
            header.append(pad(pile.getName(), COLUMN_WIDTH));
        }
        out.println(header);
        List<List<Card>> columns = board.getTableau().stream().map(CardPile::getCards).toList();
        int rows = Math.max(1, columns.stream().mapToInt(List::size).max().orElse(0));
        for (int row = 0; row < rows; row++) {
            StringBuilder line = new StringBuilder("  ");
            for (List<Card> column : columns) {
                if (row < column.size()) {
                    line.append(showCard(column.get(row), COLUMN_WIDTH));
                } else if (row == 0) {
                    line.append(pad(EMPTY_SLOT, COLUMN_WIDTH));
                } else {
                    line.append(pad("", COLUMN_WIDTH));
                }
            }
            out.println(line);
        }
    }

    /** Shows the top waste card, or the last three waste cards in Draw 3 (top card last). */
    private static String wasteText(GameState board) {
        List<Card> waste = board.getWaste().getCards();
        if (waste.isEmpty()) {
            return EMPTY_SLOT;
        }
        int shown = Math.min(board.getDrawMode().getCardCount(), waste.size());
        StringBuilder text = new StringBuilder();
        for (Card card : waste.subList(waste.size() - shown, waste.size())) {
            text.append(showCard(card, 0));
        }
        return text.toString();
    }

    /** Returns the top card's text, or an empty slot, padded to the foundation width. */
    private static String topOrEmpty(CardPile pile) {
        if (pile.isEmpty()) {
            return pad(EMPTY_SLOT, FOUNDATION_WIDTH);
        }
        return showCard(pile.getTop(), FOUNDATION_WIDTH);
    }

    /** Returns the card's text padded to the width, in red if it is a face-up red card. */
    private static String showCard(Card card, int width) {
        String text = card.toString();
        String padding = " ".repeat(Math.max(0, width - text.length()));
        if (card.isFaceUp() && card.isRed()) {
            return ConsoleColor.RED.paint(text) + padding;
        }
        return text + padding;
    }

    /** Adds spaces after the text until it reaches the width, so the columns line up. */
    private static String pad(String text, int width) {
        return text + " ".repeat(Math.max(0, width - text.length()));
    }
}
