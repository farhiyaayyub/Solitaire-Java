package com.svi.solitaire.io;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.enums.Rank;
import com.svi.solitaire.enums.Suit;
import com.svi.solitaire.game.GameState;
import com.svi.solitaire.game.ObservableBoard;
import com.svi.solitaire.game.ObservableBoard.VisibleCard;
import com.svi.solitaire.move.Move;

/**
 * Prints the board as the player sees it: the stock and the waste, the foundations, and the seven
 * columns.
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

    public void render(ObservableBoard board, int moves, GameStatus status) {
        out.println("\n  STOCK & WASTE (Draw " + board.drawMode().getCardCount() + ")");
        String stock = HIDDEN_SLOT;
        if (board.stockSize() == 0) {
            stock = EMPTY_SLOT;
        }
        out.printf("  Stock: %s  (%d cards)    Waste: %s  (%d cards)%n", stock,
                board.stockSize(), wasteText(board), board.waste().size());
        out.println("\n  FOUNDATIONS (Ace to King)");
        StringBuilder names = new StringBuilder("  ");
        StringBuilder tops = new StringBuilder("  ");
        for (Suit suit : Suit.values()) {
            names.append(pad(suit.getSymbol() + " " + suit.name(), FOUNDATION_WIDTH));
            tops.append(pad(foundationText(board, suit), FOUNDATION_WIDTH));
        }
        out.println(names);
        out.println(tops);
        renderTableau(board);
        out.println("\n  Moves: " + moves + " | " + status.getDescription());
    }

    static String cardText(VisibleCard card) {
        if (card.isHidden()) {
            return HIDDEN_SLOT;
        }
        return "[" + card.suit().getCode() + "-" + card.rank().getSymbol() + "]";
    }

    static String pileName(Move.PileRef pile) {
        return switch (pile.type()) {
            case STOCK -> "the stock";
            case WASTE -> "the waste";
            case TABLEAU -> "T" + (pile.index() + 1);
            case FOUNDATION -> "the " + Suit.fromIndex(pile.index()).name().toLowerCase(Locale.ROOT)
                    + " foundation";
        };
    }

    static VisibleCard foundationTop(ObservableBoard board, Suit suit) {
        return new VisibleCard(Rank.fromValue(board.foundations().get(suit)), suit);
    }

    private void renderTableau(ObservableBoard board) {
        out.println("\n  TABLEAU");
        StringBuilder header = new StringBuilder("  ");
        for (int column = 0; column < GameState.TABLEAU_COLUMNS; column++) {
            header.append(pad("T" + (column + 1), COLUMN_WIDTH));
        }
        out.println(header);
        int rows = Math.max(1, board.tableau().stream().mapToInt(List::size).max().orElse(0));
        for (int row = 0; row < rows; row++) {
            StringBuilder line = new StringBuilder("  ");
            for (List<VisibleCard> column : board.tableau()) {
                line.append(pad(cellText(column, row), COLUMN_WIDTH));
            }
            out.println(line);
        }
    }

    private static String cellText(List<VisibleCard> column, int row) {
        if (row < column.size()) {
            return cardText(column.get(row));
        }
        if (row == 0) {
            return EMPTY_SLOT;
        }
        return "";
    }

    private static String wasteText(ObservableBoard board) {
        List<VisibleCard> waste = board.waste();
        if (waste.isEmpty()) {
            return EMPTY_SLOT;
        }
        // In Draw 3 the last three cards drawn are shown, top card last.
        int shown = Math.min(board.drawMode().getCardCount(), waste.size());
        StringBuilder text = new StringBuilder();
        waste.subList(waste.size() - shown, waste.size())
                .forEach(card -> text.append(cardText(card)));
        return text.toString();
    }

    private static String foundationText(ObservableBoard board, Suit suit) {
        if (board.foundations().get(suit) == 0) {
            return EMPTY_SLOT;
        }
        return cardText(foundationTop(board, suit));
    }

    private static String pad(String text, int width) {
        return text + " ".repeat(Math.max(0, width - text.length()));
    }
}
