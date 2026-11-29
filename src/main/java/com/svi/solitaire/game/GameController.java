package com.svi.solitaire.game;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

import com.svi.solitaire.config.GameConfig;
import com.svi.solitaire.enums.Command;

import com.svi.solitaire.enums.DrawMode;
import com.svi.solitaire.enums.GameStatus;
import com.svi.solitaire.enums.PlayMode;
import com.svi.solitaire.io.CardFileLoader;
import com.svi.solitaire.io.ConsoleInput;
import com.svi.solitaire.io.ConsoleRenderer;
import com.svi.solitaire.io.MenuFlow;
import com.svi.solitaire.model.Deck;
import com.svi.solitaire.move.Move;
import com.svi.solitaire.move.MoveGenerator;
import com.svi.solitaire.shuffle.ShuffleConfiguration;
import com.svi.solitaire.solver.SolitaireSolverIfc;
import com.svi.solitaire.solver.SolvableDealProvider;
import com.svi.solitaire.solver.VisibleSolver;

/**
 * Runs every command: the menu, one watched game, the guaranteed deal, manual play, and
 * (through SimulationRunner) the simulations.
 *
 * @author Farhiya Ayyub
 */
public final class GameController {
    private final SolitaireSolverIfc solver;
    private final ConsoleInput consoleInput;
    private final ConsoleRenderer renderer;
    private final GameConfig config;
    private final SimulationRunner simulationRunner;
    private final MenuFlow menuFlow;

    private GameController(SolitaireSolverIfc solver, ConsoleInput consoleInput,
            ConsoleRenderer renderer, GameConfig config) {
        this.solver = Objects.requireNonNull(solver);
        this.consoleInput = consoleInput;
        this.renderer = renderer;
        this.config = config;
        this.simulationRunner = new SimulationRunner(solver, renderer);
        this.menuFlow = new MenuFlow(consoleInput);
    }

    /**
     * Builds the controller with its parts: a VisibleSolver, a ConsoleInput, and a
     * ConsoleRenderer that write to the console.
     *
     * @param input the source of the player's answers
     * @param config the program settings
     * @param args the command-line arguments, which may give the move limit
     * @return the controller
     * @throws IllegalArgumentException if the move limit is not a whole number of at least 1
     */
    public static GameController create(Scanner input, GameConfig config, String[] args) {
        int maxMoves = Command.intArgument(args, Command.MOVES_INDEX, config.maxMoves());
        ConsoleInput consoleInput = new ConsoleInput(input, System.out,
                new CardFileLoader(config.cardFilesFolder()), config.maxGameCount());
        return new GameController(new VisibleSolver(maxMoves), consoleInput,
                new ConsoleRenderer(System.out), config);
    }

    /**
     * Runs one command.
     *
     * @param command the command to run
     * @param args the command-line arguments, flags included
     * @throws IOException if the card file of validate cannot be read
     */
    public void run(Command command, String[] args) throws IOException {
        DrawMode drawMode = command.drawMode(args);
        String[] words = Command.withoutFlags(args);
        int gameCount = config.defaultGameCount();
        if (command == Command.SIMULATE || command == Command.COMPARE) {
            gameCount = Command.intArgument(words, Command.OPTION_INDEX, gameCount);
        }
        switch (command) {
            case MENU -> shuffleAndPlay();
            case VALIDATE -> {
                new CardFileLoader(config.cardFilesFolder()).load(Path.of(words[1]));
                renderer.heading("VALID: " + words[1] + " - 52 unique cards.");
            }
            case GUARANTEED -> guaranteed(Command.isCompact(words));
            case RANDOM -> automatic(ShuffleConfiguration.RANDOM, new Deck(), drawMode,
                    Command.isCompact(words));
            case SIMULATE -> simulationRunner.simulate(gameCount, drawMode);
            case COMPARE -> simulationRunner.compare(gameCount, drawMode);
            case MANUAL -> manual(drawMode);
            case HELP -> renderer.heading(Command.USAGE);
        }
    }

    /** Runs menu rounds for as long as the player wants to play again; q stops right away. */
    private void shuffleAndPlay() {
        renderer.heading("WELCOME TO KLONDIKE SOLITAIRE");
        do {
            if (!playFromMenu()) {
                return;
            }
        } while (consoleInput.playAgain());
        renderer.heading("Thank you for playing!");
    }

    /** Shuffles a copy of the deck, then lets the solver play it. */
    private void automatic(ShuffleConfiguration configuration, Deck initialDeck, DrawMode drawMode,
            boolean compact) {
        playShuffled(configuration, configuration.prepareDeck(initialDeck), drawMode, compact);
    }

    /** Replays the winning moves of a deal that is known to be winnable. */
    private void guaranteed(boolean compact) {
        SolvableDealProvider.VerifiedDeal deal = new SolvableDealProvider().create();
        SolitaireGame game = new SolitaireGame(deal.state());
        if (!compact) {
            renderer.render(game);
        }
        replay(game, deal.solution(), compact);
        game.finish(GameStatus.WON);
        renderer.render(game);
        renderer.resultDetail("Practice deal with a verified solution.");
    }

    /** Lets the player pick every move of a random game until it is won or q is typed. */
    private void manual(DrawMode drawMode) {
        Deck deck = ShuffleConfiguration.RANDOM.prepareDeck();
        SolitaireGame game = new SolitaireGame(GameState.deal(deck, drawMode));
        MoveGenerator generator = new MoveGenerator();
        while (!game.getState().isWon()) {
            renderer.render(game);
            GameState board = game.getState();
            List<Move> moves = generator.generate(board);
            renderer.showMoves(moves, board);
            Optional<Move> selected = consoleInput.selectMove(moves);
            if (selected.isEmpty()) {
                return;
            }
            game.play(selected.get());
        }
        renderer.render(game);
    }

    /** Runs one round of the menu. Returns false as soon as the player types q. */
    private boolean playFromMenu() {
        Optional<MenuFlow.Settings> chosen = menuFlow.ask();
        if (chosen.isEmpty()) {
            return false;
        }
        MenuFlow.Settings settings = chosen.get();
        if (settings.playMode() == PlayMode.WATCH_ONE) {
            automatic(settings.shuffle(), settings.deck(), settings.drawMode(), false);
            return true;
        }
        List<Deck> decks = SimulationRunner.shuffledDecks(settings.gameCount(),
                settings.shuffle());
        simulationRunner.run(settings.shuffle(), decks, settings.drawMode(), false);
        if (consoleInput.wantsToWatchSimulationGame()) {
            renderer.heading("WATCHING SIMULATED GAME 1");
            playShuffled(settings.shuffle(), decks.getFirst(), settings.drawMode(), false);
        }
        return true;
    }

    /** Deals a copy of the shuffled deck, lets the solver play it, and prints the result. */
    private void playShuffled(ShuffleConfiguration configuration, Deck shuffledDeck,
            DrawMode drawMode, boolean compact) {
        renderer.playing(configuration, drawMode);
        // Dealing empties a deck, so deal a copy and keep the original for watching again.
        Deck copy = new Deck(shuffledDeck.getDrawOrder());
        SolitaireGame game = new SolitaireGame(GameState.deal(copy, drawMode));
        if (!compact) {
            renderer.render(game);
        }
        SolitaireSolverIfc.Result result = solver.solve(game.getState());
        // The solver played on a copy; replaying checks every move again on the real game.
        replay(game, result.moves(), compact);
        game.finish(result.status());
        renderer.render(game);
        renderer.resultDetail(result.detail());
    }

    /** Replays the moves on the real game, so each is checked again; prints them unless compact. */
    private void replay(SolitaireGame game, List<Move> moves, boolean compact) {
        for (Move move : moves) {
            if (!compact) {
                renderer.nextMove(move, game.getState());
            }
            game.play(move);
            if (!compact) {
                renderer.render(game);
            }
        }
    }
}
