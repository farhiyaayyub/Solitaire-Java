# Java Console Klondike Solitaire

A console Klondike Solitaire game in Java 21+. The player chooses a deck (a new standard deck or a card file), a
shuffle (Random, In-Faro, Out-Faro, or None), Draw 1 or Draw 3, and how many games to play. The computer player
then plays every move, using only the cards a real player could see. No external libraries are used by the
program.

## Run

With Maven, from the project folder:

```text
mvn package
java -jar target/klondike-solitaire-1.0.0.jar                                  # interactive menu
java -jar target/klondike-solitaire-1.0.0.jar draw=3                           # one Draw 3 game, move by move
java -jar target/klondike-solitaire-1.0.0.jar deck=input.txt shuffle=none      # play a card file as it is
java -jar target/klondike-solitaire-1.0.0.jar shuffle=in games=100             # win rate over 100 games
```

On Windows without Maven, `./run.ps1` compiles and runs the program with the same arguments (for example
`./run.ps1 games=100`), and `./demo-validation.ps1` runs every valid and invalid sample card file.

### Interactive menu

Without arguments the program asks, one question at a time:

1. **Deck:** `[1]` standard deck, or `[2]` card file (a wrong file name is asked again).
2. **Shuffle:** `[1]` Random or `[2]` Perfect shuffle, then In-Faro or Out-Faro. A card file also offers `[3]` No
   shuffle.
3. **Draw:** `[1]` Draw 1 or `[3]` Draw 3.
4. **Mode (standard deck):** `[1]` watch one game move by move, or `[2]` test the win rate over 1 to 100 games.

After the games it asks whether to play again. Type `q` at any question to quit. The menu offers exactly the
choices of the batch arguments below, and its answers are checked by the same `Arguments.parse()`.

### Arguments (batch run)

With arguments the program runs without questions. Every argument is optional and written as `name=value`, in
any order:

| Argument | Values | Default | Meaning |
| --- | --- | --- | --- |
| `deck` | `standard` or a card file | `standard` | A new 52-card deck, or the deck in a card file |
| `shuffle` | `random`, `in`, `out`, `none` | `random` | Random, In-Faro, Out-Faro, or no shuffle |
| `draw` | `1`, `3` | `1` | How many cards one draw turns over |
| `games` | `1` to `simulation.maxGameCount` | `1` | With 1 every move and board is shown; with more, one line per game and a summary |

The arguments are read once into the `Arguments` record, so the rest of the program uses named values such as
`arguments.drawMode()`, never `args[0]`. A wrong name or value stops the program with the list of arguments.

Exit codes: `0` success, `1` file or game error, `2` invalid arguments, card file, or settings.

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
| `solver.maxMoves` | 3000 | Most moves the computer player makes in one game |
| `simulation.maxGameCount` | 100 | Highest value of `games` |
| `cardFiles.folder` | card-files | Folder searched when only a card file name is given |

An unknown setting name, a value that is not a whole number, or a value below 1 stops the program with an error
that names the file and the setting. A missing `solitaire.properties` means "use the defaults", so the JAR also
starts from any other folder.

## Tests and code style

```text
mvn test       # runs the unit tests in src/test/java (JUnit 5, Arrange-Act-Assert)
mvn validate   # runs Checkstyle with the rules in checkstyle.xml
```

The tests cover the deck and card rules, every pile, dealing and playing moves, the look-ahead, the card file
loader, the shuffles, the settings and the arguments, and the computer player (the bundled deck is won in both
draw modes, no position is ever reached twice, and choosing a move does not change the game). Checkstyle enforces
the coding standard: lines of at most 100 characters, files of at most 200 lines, methods of at most 30 lines,
loops and `if` statements nested at most two deep, no ternary operator, braces on every block, constants on the
left of `equals`, and no empty `catch` block. `mvn package` runs both before it builds the JAR.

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

## Design

### One game, one board

`SolitaireGame` holds the only board of a game. The computer player and the screen never get the board itself:

- The computer player receives the game as a `GameViewIfc`, which offers only the visible board
  (`ObservableBoard`, with every face-down card hidden), the legal moves, and `preview(move)`, the visible board a
  move would lead to. It cannot see a face-down card or change the game.
- The screen (`ConsoleRenderer`, `BoardRenderer`) prints the same `ObservableBoard`.
- `GameController` asks the player for one move at a time and plays it with `SolitaireGame.play()`, which checks
  the move with `MoveValidator` first.

### Computer player (`VisibleSolver`)

Each turn the player:

1. Remembers the current visible position.
2. Ranks every legal move by its `MovePriority` and, for equal priority, by how deep a hidden card it uncovers and
   how many cards it moves.
3. Plays the best move that does not lead back: a move is skipped when its preview is a position already reached,
   or when it is a column move that only restores an earlier column layout. A layout is the set of columns with
   their order ignored, because the seven columns are interchangeable.

If every legal move leads back, the game ends as **STUCK**; after 3,000 moves it ends as **LIMIT_REACHED**. There
is no time limit, so a result never depends on the speed of the computer.

**Priorities** (`MovePriority`, best first). No points are kept during a game, so only the order matters:

| Level | Move | Why |
| ---: | --- | --- |
| 1 | Safe move to a foundation | No tableau card can still need it |
| 2 | Move that uncovers a face-down card | Seeing new cards is the most useful progress |
| 3 | Waste to tableau | Brings a waste card into play |
| 4 | Column move that empties its column | Makes room for a King |
| 5 | Other column move | Rearranges the tableau |
| 6 | Unsafe move to a foundation | Allowed, but the card may still be needed |
| 7 | Draw | Only when nothing better is available |
| 8 | Recycle the waste | Last resort |
| 9 | Foundation back to tableau | Usually a step backwards |
| 10 | Whole column onto an empty column | Changes nothing useful |

A card is safe on its foundation when it is an Ace or a 2, or when both opposite-color foundations are at least one
rank lower and the other same-color foundation at least two ranks lower.

### Moves and piles

A `Move` names its two piles with a `PileRef` (a `PileType` and an index), and each `MoveType` knows which kinds of
pile it connects and how many cards it may carry, so a mismatched move cannot be created. `MoveGenerator` builds
every candidate move and keeps the legal ones; the order is fixed, so a deal is always played the same way.

Every pile decides for itself which cards it may give (`canGive`) and receive (`canReceive`): a column gives only a
face-up run and receives one rank lower in the other color, a foundation receives the next card of its suit, the
stock receives only the whole waste when it is empty. So `MoveValidator` uses one check for every kind of move, and
playing a move is one call, `source.moveTo(destination, count)`.

### Shuffling (`ShuffleStrategyIfc`, Strategy pattern)

- **Random:** Fisher-Yates through `Collections.shuffle(list)`.
- **Faro (perfect shuffle):** split the 52 cards into two halves of 26 and interleave them. **In-Faro** takes the
  second half first; **Out-Faro** takes the first half first. The two classes differ only in
  `startsWithSecondHalf()`.
- **None:** keeps the deck's order.
- A Faro shuffle is not random, so a standard deck is mixed randomly first; otherwise every game would be the same
  deal. A card file is shuffled from the file's order.

### Packages

```text
com/svi/solitaire/
  Main                         entry point: runs the arguments as a batch, or opens the menu
  config/   GameConfig, Arguments
  enums/    Rank, Suit, DrawMode, GameStatus, PileType, MoveType, MovePriority
  model/    Card, Deck
  pile/     CardPile (abstract) <- StockPile, WastePile, TableauPile, FoundationPile
  move/     Move, MoveValidator, MoveGenerator
  game/     SolitaireGame (implements GameViewIfc), GameState, ObservableBoard, GameController
  solver/   SolitaireSolverIfc (interface) <- VisibleSolver
  shuffle/  ShuffleStrategyIfc (interface) <- RandomShuffle, NoShuffle, FaroShuffle (abstract) <- InFaroShuffle,
            OutFaroShuffle; ShuffleType, ShuffleConfiguration
  io/       ConsoleMenu, ConsoleRenderer, BoardRenderer, CardFileLoader
```

### Object-oriented principles

- **Encapsulation:** all fields are private; a `Card` cannot change (turning it over returns a new card); cards
  leave a pile only through `moveTo`, which checks both piles' rules; the game's board is never handed out.
- **Abstraction:** `GameViewIfc`, `SolitaireSolverIfc`, and `ShuffleStrategyIfc` are interfaces; `GameController`
  receives its solver and renderer in its constructor; `ObservableBoard` is the player's view of the board.
- **Inheritance:** the four piles extend `CardPile`; `InFaroShuffle` and `OutFaroShuffle` extend `FaroShuffle`.
- **Polymorphism:** `canGive`, `canReceive`, and `receive` are overridden by each pile; `TableauPile` overrides
  `onTopRemoved()` to turn the new top card face up; each `ShuffleType` holds its strategy.

### Comments

The code follows "comment the why, not the what": every class has a one-sentence Javadoc comment, and a `//`
comment explains a choice only where the reason is not obvious.

## Measured win rates

1,000 random deals per draw mode with the default limit of 3,000 moves:

| Draw mode | Won | Limit reached | Average moves per game |
| --- | ---: | ---: | ---: |
| Draw 1 | 49.5% | 0 | 239 |
| Draw 3 | 16.5% | 0 | 132 |

The bundled `card-files/input.txt` with `shuffle=none` is won in 225 moves (Draw 1) and 302 moves (Draw 3). The
deals are random, so another run gives slightly different numbers.

## Limits

The computer player follows fixed priorities and does not search ahead beyond one move, so it can miss wins and
stop without proving a loss. Some Klondike deals cannot be won at all.
