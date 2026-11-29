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
 * Prints the board: the stock and the waste, the foundations, the seven columns, a legend, and the
 * move count and status.
 *
 * @author Farhiya Ayyub
 */
public final class BoardRenderer {
    private static final String EMPTY_SLOT = "[     ]";
    private static final String HIDDEN_SLOT = "[XX]";
    private static final int COLUMN_WIDTH = 9;
    private static final int FOUNDATION_WIDTH = 17;

    private final PrintStream out;

    public BoardRenderer(PrintStream out) {
        this.out = Objects.requireNonNull(out);
    }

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

    static void section(PrintStream out, String title) {
        out.println("\n  " + ConsoleColor.CYAN.paint(title));
    }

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

    private static String topOrEmpty(CardPile pile) {
        if (pile.isEmpty()) {
            return pad(EMPTY_SLOT, FOUNDATION_WIDTH);
        }
        return showCard(pile.getTop(), FOUNDATION_WIDTH);
    }

    private static String showCard(Card card, int width) {
        String text = card.toString();
        String padding = " ".repeat(Math.max(0, width - text.length()));
        if (card.isFaceUp() && card.isRed()) {
            return ConsoleColor.RED.paint(text) + padding;
        }
        return text + padding;
    }

    private static String pad(String text, int width) {
        return text + " ".repeat(Math.max(0, width - text.length()));
    }
}
