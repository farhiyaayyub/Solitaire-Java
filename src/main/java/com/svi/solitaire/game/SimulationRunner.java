package com.svi.solitaire.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.io.ConsoleRenderer;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.shuffle.ShuffleConfiguration;
import com.svi.solitaire.shuffle.ShuffleType;
import com.svi.solitaire.solver.SolitaireSolverIfc;

/**
 * Plays many automatic games quickly and reports the win rate: the simulate and compare commands,
 * and the "Test win rate" choice of the menu.
 *
 * @author Farhiya Ayyub
 */
public final class SimulationRunner {
    private final SolitaireSolverIfc solver;
    private final ConsoleRenderer renderer;

    public SimulationRunner(SolitaireSolverIfc solver, ConsoleRenderer renderer) {
        this.solver = Objects.requireNonNull(solver);
        this.renderer = Objects.requireNonNull(renderer);
    }

    public void simulate(int gameCount, DrawMode drawMode) {
        ShuffleConfiguration random = ShuffleConfiguration.RANDOM;
        run(random, shuffledDecks(gameCount, random), drawMode, true);
    }

    public void compare(int gameCount, DrawMode drawMode) {
        List<Deck> randomDecks = shuffledDecks(gameCount, ShuffleConfiguration.RANDOM);
        run(ShuffleConfiguration.RANDOM, randomDecks, drawMode, true);
        for (ShuffleType faro : List.of(ShuffleType.IN, ShuffleType.OUT)) {
            ShuffleConfiguration configuration = new ShuffleConfiguration(faro, 1, false);
            run(configuration, randomDecks.stream().map(configuration::prepareDeck).toList(),
                    drawMode, true);
        }
    }

    public void run(ShuffleConfiguration configuration, List<Deck> decks, DrawMode drawMode,
            boolean showEachGame) {
        renderer.heading("SOLITAIRE SIMULATION REPORT");
        renderer.playing(configuration, drawMode);
        long started = System.nanoTime();
        int won = 0;
        int limited = 0;
        int stuck = 0;
        long totalMoves = 0;
        for (int gameIndex = 0; gameIndex < decks.size(); gameIndex++) {
            Deck copy = new Deck(decks.get(gameIndex).getDrawOrder());
            SolitaireGame game = new SolitaireGame(GameState.deal(copy, drawMode));
            SolitaireSolverIfc.Result result = solver.solve(game.getState());
            result.moves().forEach(game::play);
            game.finish(result.status());
            switch (game.getStatus()) {
                case WON -> won++;
                case LIMIT_REACHED -> limited++;
                default -> stuck++;
            }
            totalMoves += game.getMoves();
            if (showEachGame) {
                renderer.simulationGame(gameIndex + 1, game.getStatus(), game.getMoves());
            }
        }
        Tally tally = new Tally(decks.size(), won, limited, stuck, totalMoves);
        renderer.simulationSummary(tally, System.nanoTime() - started);
    }

    /** The counts of one simulation. */
    public record Tally(int games, int won, int limited, int stuck, long totalMoves) {
    }

    public static List<Deck> shuffledDecks(int gameCount, ShuffleConfiguration configuration) {
        if (gameCount < 1) {
            throw new IllegalArgumentException("Game count must be at least 1");
        }
        List<Deck> decks = new ArrayList<>(gameCount);
        for (int gameIndex = 0; gameIndex < gameCount; gameIndex++) {
            decks.add(configuration.forGame(gameIndex).prepareDeck());
        }
        return decks;
    }
}
