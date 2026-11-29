# Java Console Klondike Solitaire

A console Klondike Solitaire game in Java 21+. Choose a deck (standard or loaded from a card file), a shuffle
(Random, In-Faro, Out-Faro), and Draw 1 or Draw 3. The built-in solver then plays the game automatically using only
the cards a real player could see, and every move is replayed and checked by the game engine. Settings live in an
external configuration file, so they can change without rebuilding. No external libraries are used.

## Run

With Maven (any operating system), from the project folder:

```text
mvn package
java -jar target/klondike-solitaire-1.0.0.jar                      # interactive menu
java -jar target/klondike-solitaire-1.0.0.jar guaranteed --compact # a deal with a verified winning solution
java -jar target/klondike-solitaire-1.0.0.jar random --compact     # one new random deal
java -jar target/klondike-solitaire-1.0.0.jar simulate 100         # win rate over 100 random deals
java -jar target/klondike-solitaire-1.0.0.jar compare 100          # Random vs In-Faro vs Out-Faro on the same decks
java -jar target/klondike-solitaire-1.0.0.jar validate input.txt   # check a card file without playing
java -jar target/klondike-solitaire-1.0.0.jar manual               # choose each move yourself
java -jar target/klondike-solitaire-1.0.0.jar help
```

On Windows without Maven, `./run.ps1` compiles and runs the same commands (for example `./run.ps1 simulate 100`),
and `./demo-validation.ps1` checks every valid and invalid card file.

`random`, `simulate`, and `compare` also accept a move limit for one run, for example `random --compact 5000` or
`simulate 100 5000`.

Two options may be added anywhere on the command line:

- `--draw3` plays Draw 3 instead of Draw 1 (`random`, `simulate`, `compare`, and `manual`), for example
  `simulate 100 --draw3`.
- `--no-color` prints plain text without color codes, for example to save the output to a file:
  `java -jar target/klondike-solitaire-1.0.0.jar simulate 100 --no-color > results.txt`.

Exit codes: `0` success, `1` file or game error, `2` invalid input or invalid settings.

### Interactive menu

1. **Deck:** `[1]` new standard deck, or `[2]` card file (errors are shown in red, and you can retry).
2. **Shuffle:** `[1]` Random or `[2]` Perfect Shuffle. For a perfect shuffle, choose In-Faro or Out-Faro, how
   many times to shuffle (up to 52 for In-Faro and 8 for Out-Faro, after which the deck is back in order), and,
   for a standard deck, whether to start from an ordered deck or a randomly mixed one. Card files also offer
   `[3]` No shuffle.
3. **Draw:** `[1]` Draw 1 or `[3]` Draw 3.
4. **Mode (standard deck only):** watch one game, or test the win rate over 1 to 100 games.

Enter `q` at any prompt to exit. Invalid choices are re-asked; end of input exits safely.

### Card files

A card file holds exactly 52 distinct cards separated by spaces, commas, or new lines, such as `H-A D-2 C-10 S-K`.
Suits are `H D C S`; ranks are `A 2-10 J Q K`; case is ignored. The first card in the file is the first card dealt.
A bare file name such as `input.txt` is looked up in `card-files/`. See [card-files/README.md](card-files/README.md)
for the sample valid and invalid files.

### Settings

| File | Role |
| --- | --- |
| `src/main/resources/default.properties` | Default value of every setting. Packaged with the program. Also defines which setting names exist. |
| `solitaire.properties` (project folder) | Your settings. Every line starts commented out (`#`); remove the `#` and edit the value to change it. No rebuild needed. |

| Setting | Default | Meaning |
| --- | ---: | --- |
| `solver.maxMoves` | 3000 | Most moves the solver plays in one game |
| `simulation.defaultGameCount` | 100 | Games for `simulate` and `compare` when no count is given |
| `simulation.maxGameCount` | 100 | Highest game count the menu accepts |
| `cardFiles.folder` | card-files | Folder searched when only a card file name is typed |

`GameConfig` reads the defaults, lets `solitaire.properties` replace them, and checks every value. An unknown name,
a value that is not a whole number, or a value below 1 stops the program with a red `Configuration error` that
names the file and the setting. A missing `solitaire.properties` simply means "use the defaults", so the JAR also
starts from any other folder. The card-files folder is only needed when a card file is loaded.

## Tests and code style

```text
mvn test       # runs the unit tests in src/test/java (JUnit 5, Arrange-Act-Assert)
mvn validate   # runs Checkstyle with the rules in checkstyle.xml
```

The tests cover the card and deck rules, every pile, dealing and playing moves, the card file loader,
the shuffles, the settings and the commands, and the solver (the bundled deck is won in both draw
modes and no position is ever reached twice). Checkstyle enforces the coding standard: lines of at
most 100 characters, files of at most 200 lines, methods of at most 30 lines, no ternary operator,
braces on every block, constants on the left of `equals`, and no empty `catch` block. `mvn package`
runs both before it builds the JAR.

## Rules implemented

- Deal: tableau columns of 1 to 7 cards, left to right, only the top card face up; the other 24 cards form the stock.
- Tableau: build down in alternating colors; only a King (or a sequence starting with a King) may fill an empty
  column; only face-up sequences move; the newly exposed card is turned face up.
- Foundations: one per suit, Ace to King, one card at a time. A foundation card may be moved back to the tableau.
- Stock: draws 1 or 3 cards (or fewer if fewer remain); the empty stock can be refilled from the waste in the
  original order, without limit. Only the top waste card can be played. In Draw 3 the last three waste cards are
  shown, top card last.
- Every move is checked by `MoveValidator` before it is applied, and after every move the board is checked to still
  hold exactly 52 distinct cards. A game can be marked won only when all 52 cards are on the foundations.

## Algorithms

### 1. Solver: greedy search with position memory (`VisibleSolver`)

The solver plays like a careful human: it sees only face-up cards, follows the real rules, and never goes back to
where it has already been. Each turn:

1. If all 52 cards are on the foundations, stop with **WON**.
2. List every legal move (`MoveGenerator`).
3. For each move, play it on a copy of the board and build the visible position after it (`ObservableBoard`, with
   every face-down card replaced by a hidden marker). Skip the move if it leads back (see below).
4. Score the remaining moves from the visible board only and play the best one.
5. If every legal move was skipped, stop with **STUCK**.
6. Remember the new position.

The game also stops with **LIMIT_REACHED** after 3,000 moves. There is no time limit, so a result never depends on
the speed of the computer. On a tie the move listed first wins, so the solver always plays the same deal the same
way.

**Loop prevention.** The solver keeps a `HashSet<ObservableBoard>` of every visible position reached in the
game, and a `HashSet` of every column layout reached. A layout is the set of columns with their order ignored,
because the seven columns are interchangeable: moving runs between empty columns is not progress. A move is skipped
when it leads to a position already reached, or when it is a column-to-column move that only restores an earlier
layout. This stops back-and-forth moves: over 1,000 random Draw 1 games no game reached the move limit, and a game
averaged 239 moves (see [Measured win rates](#measured-win-rates)).

**Scores** (the `MoveScore` enum)

| Move | Score | Why |
| --- | ---: | --- |
| Safe move to a foundation | 500 | The card can never be needed in the tableau again |
| Move that uncovers a face-down card | +300 + cards still under it | Seeing new cards is the most useful progress; deeper columns first |
| Waste to tableau | 80 | Brings a waste card into play |
| Column move that empties the source column | 30 + 0.1 per card | Makes room for a King |
| Other column move | 20 + 0.1 per card | Prefers moving longer sequences |
| Unsafe move to a foundation | 12 | Allowed, but the card may still be needed |
| Draw | 5 | Only when nothing better is available |
| Recycle the waste | 1 | Last resort |
| Foundation back to tableau | -100 | Usually a step backwards |
| Whole column onto an empty column | -200 | Changes nothing useful |

**Safe foundation move.** Aces and 2s are always safe. A higher card is safe when both opposite-color foundations
are at least one rank lower and the other same-color foundation is at least two ranks lower, because then no
tableau card can still need it to build on.

**Replay check.** The solver plays on its own copy of the board. `GameController` then replays every chosen move on
the real game through `SolitaireGame.play()`, which validates each move again.

**Honest play.** Moves are scored only from the `ObservableBoard`. The one-move look-ahead on a copy of the real
board is used only to ask "has this position been reached before?". A move that turns over a hidden card always
leads to a new position, whatever the card is, so a hidden card can never change which move is chosen.

### 2. Move generation: generate and test (`MoveGenerator`)

A `Move` names its two piles with a `PileRef` (a `PileType` such as `TABLEAU` or `FOUNDATION`, and an index), and
each `MoveType` knows which kinds of pile it connects, so a mismatched move cannot be created. Every candidate move
is built with a factory method of `Move` (`Move.tableauToTableau(from, to, count)`, `Move.wasteToFoundation(suit)`,
`Move.draw(count)`, ...) and kept only if `MoveValidator` says it is legal. Only
column-to-column moves try more than one card (every count up to the column size). The order is fixed, so the same
board always gives the same list.

### 3. Shuffling (`ShuffleStrategyIfc`, Strategy pattern)

- **Random:** Fisher-Yates through `Collections.shuffle(list)`, O(n). Every call gives a new random order.
- **Faro (perfect shuffle):** split the 52 cards into two halves of 26 and interleave them one card at a time, O(n).
  **In-Faro** takes the second half first (the top card moves to position 2); **Out-Faro** takes the first half first
  (the top and bottom cards stay in place). The two classes differ only in `startsWithSecondHalf()`.
- **No shuffle:** keeps the card file's order.
- `ShuffleConfiguration` holds the shuffle, how many times to apply it, and whether to mix the deck randomly
  first. Starting from an ordered deck shows exactly what a perfect shuffle does; after 8 Out-Faro or 52 In-Faro
  shuffles the deck is back in its first order. A Faro shuffle is not random, so in a win-rate test from an
  ordered deck each game uses one more shuffle than the one before, which gives every game a different deal. On
  a card file, the file order is used directly.
- After any shuffle, a new `Deck` is built, which checks again for exactly 52 distinct cards.

### 4. Deal (`GameState.deal`)

Column 1 gets 1 card, column 2 gets 2, up to column 7 with 7 (28 cards); only the last card of each column is face
up. The remaining 24 cards go to the stock face down. The board is then checked to hold 52 distinct cards.

### 5. Validation

| What | Where | How |
| --- | --- | --- |
| Settings | `GameConfig.load()` | Known names only, whole numbers, at least 1 |
| Command and arguments | `Command.parse()` | Known command, argument count, `--compact`/`--verbose`, `--draw3`, whole numbers |
| Card file | `CardFileLoader` | Line by line: `suit-rank` format, known suit and rank, no duplicate (`HashSet`), exactly 52; every error names its line |
| Deck after a shuffle | `Deck` constructor | No duplicate, exactly 52 |
| Each move | `MoveValidator`, each pile's `accepts()` | The rules above; `count` must be 1 except between columns and for draws |
| Board after each move | `GameState.verify()` | Exactly 52 distinct cards, O(n) with a `HashSet` |
| Menu answers | `ConsoleInput` | Re-asks until valid; range 1 to the maximum for numbers |

### 6. Win rate (`SimulationRunner`, `ConsoleRenderer.simulationSummary`)

Every game is a new random deal. `SimulationRunner.run` counts each game as won, limit reached, or stuck, and
`ConsoleRenderer.simulationSummary` computes the win rate as `100.0 * won / games` (shown with 2 decimals). The
`100.0` makes the division use decimals; `100 * won / games` would be integer division and drop them.

`compare` makes one random deck per game first. The Random row plays those decks as they are, and the In-Faro and
Out-Faro rows apply their perfect shuffle to the same decks, so only the shuffle method differs.

## Design

```text
com/svi/solitaire/
  Main                              entry point: reads the settings and runs the command
  config/       GameConfig                 reads and checks the settings files
  enums/        Rank, Suit, GameStatus, MoveType, MoveScore, PileType, DrawMode, PlayMode, Command
  model/        Card, Deck
  pile/         CardPile (abstract) <- StockPile, WastePile, TableauPile, FoundationPile
  shuffle/      ShuffleStrategyIfc (interface) <- RandomShuffle, NoShuffle, FaroShuffle (abstract) <- InFaroShuffle,
                OutFaroShuffle; ShuffleType, ShuffleConfiguration
  move/         Move, MoveValidator, MoveGenerator
  game/         GameState, SolitaireGame, GameController, SimulationRunner
  solver/       SolitaireSolverIfc (interface) <- VisibleSolver; ObservableBoard, SolvableDealProvider
  io/           ConsoleInput, MenuFlow, ConsoleRenderer, BoardRenderer, ConsoleColor, CardFileLoader

card-files/                         sample card files (user input, not part of the program)
src/main/resources/                 default.properties (packaged with the program)
solitaire.properties                your settings (all commented out by default)
```

### How to read the code comments

Every class has a one-sentence Javadoc comment, and so do the important methods (the rules, the
solver, the deal, loading files, and the commands), with `@param`, `@return`, and `@throws`. Simple
getters and small helpers have no comment, because their names already say what they do. Press
**Ctrl+Q** on a name in IntelliJ to see a comment formatted.

### Object-oriented principles

**Encapsulation**
- All fields are private. A `Card` cannot change: turning it over (`faceUp()`, `faceDown()`) returns a new card, so
  no outside class can flip a card that lies on the board.
- Cards leave a pile only through rule-checked methods: `moveTopTo()` checks the destination's `accepts()`,
  `TableauPile.moveSequenceTo()` checks the run, and `StockPile.drawTo()`/`recycle()` check the stock. `takeTop()` is
  protected.
- `SolitaireGame` owns its board privately and changes it only through `play(move)`, which validates first.
- Records such as `Move`, `GameConfig`, `ObservableBoard`, and `SolitaireSolverIfc.Result` cannot change after
  creation; `GameConfig` checks every setting when it is created.

**Abstraction**
- `CardPile` defines what every pile can do without saying how each pile's rule works. It holds its cards in a list
  instead of being a list itself.
- `ShuffleStrategyIfc` and `SolitaireSolverIfc` are interfaces. `GameController` receives a `SolitaireSolverIfc`, a
  `ConsoleInput`, and a `ConsoleRenderer` in its constructor and never depends on
  `VisibleSolver` directly (dependency injection). `ConsoleInput` and `ConsoleRenderer` receive the `PrintStream`
  they write to.
- `MenuFlow` asks the menu questions and returns one `Settings` record, so only it knows the menu answers.
- `ObservableBoard` hides face-down cards, so the solver cannot cheat.

**Inheritance**
- The four piles extend `CardPile` and share its storage and operations.
- `InFaroShuffle` and `OutFaroShuffle` extend `FaroShuffle`, which holds the shared interleaving algorithm. Each
  subclass only says which half goes first.

**Polymorphism**
- `accepts(Card)` is implemented by every pile: a tableau needs one rank lower in the opposite color, a foundation
  needs the same suit one rank higher, and stock and waste accept nothing.
- `TableauPile` overrides the `onTopRemoved()` hook to turn the newly exposed card face up.
- `getName()` is implemented by every pile ("T3", "the waste", "the clubs foundation"), so `ConsoleRenderer`
  describes a move without checking which kind of pile it has.
- `MoveValidator` and `SolitaireGame` handle every single-card move with the same code,
  `destination.accepts(source.getTop())` and `source.moveTopTo(destination)`. Java chooses the right rule at run time.
- `ShuffleConfiguration` calls `type.getStrategy().shuffle(...)` without knowing which shuffle it has.

### Data structures

- `CardPile` uses an `ArrayList` with the top card at the end, so adding or removing the top card is O(1). The
  tableau needs cards in the middle of a column: to check a moving sequence, to find its lowest card, to see whether
  a hidden card lies under it, and to print each row.
- `Deck` keeps its cards in an `ArrayDeque` with the next card at the front: a deck is filled once and then only
  drawn from the front, and a `Deque` does both in O(1).
- `GameState` keeps foundations in an `EnumMap` keyed by suit.
- `VisibleSolver` uses a `HashSet` of visible positions and a `HashSet` of column layouts.
- `ObservableBoard` keeps the foundation sizes in a map keyed by suit; each `Suit` also has a fixed index
  (0 to 3) used in moves, so no code depends on `ordinal()`.
- Duplicate checks use `HashSet`.

## Measured win rates

1,000 random deals per draw mode with the default limit of 3,000 moves, every game replayed through the engine:

| Draw mode | Won | Limit reached | Average moves per game |
| --- | ---: | ---: | ---: |
| Draw 1 | 49.6% | 0 | 239 |
| Draw 3 | 16.3% | 0 | 132 |

The bundled `card-files/input.txt` with no shuffle is won in 225 moves (Draw 1) and 302 moves (Draw 3).

Example run of `compare 300` (Draw 1, the same 300 random decks for each row):

| Method | Games | Win rate | Limit reached |
| --- | ---: | ---: | ---: |
| Random | 300 | 52.67% | 0 |
| Random start + In-Faro | 300 | 56.67% | 0 |
| Random start + Out-Faro | 300 | 54.33% | 0 |

Because a Faro shuffle of a random deck is still a random deck, the three rows are expected to be similar. These are
results for one sample of random deals, so another run gives different numbers; with only 100 games the rows can
differ by 10 points or more.

## Limits

The solver is a fixed heuristic, not a complete search over hidden cards, so it can miss wins and stop without
proving a loss. Some Klondike deals cannot be won at all. Only one constructed guaranteed deal is included.
