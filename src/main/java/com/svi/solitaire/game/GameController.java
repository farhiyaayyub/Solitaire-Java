package com.svi.solitaire.game;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.svi.solitaire.config.Arguments;
import com.svi.solitaire.config.GameConfig;
import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.io.CardFileLoader;
import com.svi.solitaire.io.ConsoleRenderer;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.shuffle.ShuffleConfiguration;
import com.svi.solitaire.solver.SolitaireSolverIfc;

/**
 * Plays the games the player asked for: one game shown move by move, or many games with a
 * summary of the results.
 *
 * @author Farhiya Ayyub
 */
public final class GameController {
    private final GameConfig config;
    private final SolitaireSolverIfc solver;
    private final ConsoleRenderer renderer;

    public GameController(GameConfig config, SolitaireSolverIfc solver,
            ConsoleRenderer renderer) {
        this.config = Objects.requireNonNull(config);
        this.solver = Objects.requireNonNull(solver);
        this.renderer = Objects.requireNonNull(renderer);
    }

    public void run(Arguments arguments) throws IOException {
        Deck startDeck = loadDeck(arguments);
        // A Faro shuffle is not random, so a standard deck is mixed first to get different deals.
        boolean randomStart = arguments.shuffle().isFaro() && arguments.isStandardDeck();
        ShuffleConfiguration shuffle = new ShuffleConfiguration(arguments.shuffle(), randomStart);
        renderer.playing(arguments.shuffle(), arguments.drawMode(), arguments.games());
        if (arguments.games() == 1) {
            SolitaireGame game = play(shuffle.prepareDeck(startDeck), arguments.drawMode(), true);
            renderer.result(game.getStatus());
            return;
        }
        playMany(startDeck, shuffle, arguments);
    }

    private Deck loadDeck(Arguments arguments) throws IOException {
        if (arguments.isStandardDeck()) {
            return new Deck();
        }
        return new CardFileLoader(config.cardFilesFolder()).load(Path.of(arguments.deck()));
    }

    private void playMany(Deck startDeck, ShuffleConfiguration shuffle, Arguments arguments) {
        long started = System.nanoTime();
        Map<GameStatus, Integer> results = new EnumMap<>(GameStatus.class);
        long totalMoves = 0;
        for (int number = 1; number <= arguments.games(); number++) {
            SolitaireGame game = play(shuffle.prepareDeck(startDeck), arguments.drawMode(), false);
            results.merge(game.getStatus(), 1, Integer::sum);
            totalMoves += game.getMoves();
            renderer.gameResult(number, game.getStatus(), game.getMoves());
        }
        renderer.summary(new ConsoleRenderer.Summary(arguments.games(),
                results.getOrDefault(GameStatus.WON, 0),
                results.getOrDefault(GameStatus.LIMIT_REACHED, 0),
                results.getOrDefault(GameStatus.STUCK, 0), totalMoves),
                System.nanoTime() - started);
    }

    private SolitaireGame play(Deck deck, DrawMode drawMode, boolean show) {
        SolitaireGame game = new SolitaireGame(deck, drawMode);
        solver.startGame();
        if (show) {
            renderer.render(game);
        }
        while (game.getStatus() == GameStatus.RUNNING) {
            playTurn(game, show);
        }
        return game;
    }

    private void playTurn(SolitaireGame game, boolean show) {
        if (game.getMoves() >= config.maxMoves()) {
            game.finish(GameStatus.LIMIT_REACHED);
            return;
        }
        Optional<Move> move = solver.chooseMove(game);
        if (move.isEmpty()) {
            game.finish(GameStatus.STUCK);
            return;
        }
        if (show) {
            renderer.nextMove(move.get(), game.getBoard());
        }
        game.play(move.get());
        if (show) {
            renderer.render(game);
        }
    }
}
