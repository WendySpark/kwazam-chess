# Kwazam Chess

A Java Swing implementation of Kwazam Chess for **CCP6224 Object Oriented
Analysis and Design**, built with a strict Model-View-Controller separation
and several classic design patterns beyond MVC (see [Design Patterns](#design-patterns-used)).

## Compiling and running from the command line

Requires JDK 8 or newer. No external dependencies, no build tool needed.
Run `java` from the project root (as below) so it can find `assets/pieces/`
next to it - the piece artwork loads from there at runtime.

### Windows (PowerShell or cmd)

```
cd Kwazam_Chess
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
java -cp bin com.kwazam.chess.Main
```

### macOS / Linux

```
cd Kwazam_Chess
find src -name "*.java" > sources.txt
javac -d bin @sources.txt
java -cp bin com.kwazam.chess.Main
```

(Note the capitalization of `com/kwazam/chess` matters on macOS/Linux even
though Windows ignores it — the source tree already uses consistent
lowercase package directories, so this is only a heads-up, not a fix you
need to make.)

## How to play

1. **New Game** starts with the standard Kwazam Chess setup: a 5x8 board,
   BLUE moves first.
2. Click a piece belonging to the player whose turn it is — its legal
   moves are highlighted with green dots.
3. Move it either way: click a highlighted square to move there, or just
   drag the piece straight onto a highlighted square in one motion. Both
   work interchangeably move to move. Dropping on an invalid square (or
   back where it started) just cancels the move and snaps the piece back.
4. The board automatically flips 180° each turn so whichever side is
   moving always has their own pieces nearest them.
5. Every 2 full turns, **all Tor pieces become Xor and all Xor pieces
   become Tor**, simultaneously — watch the "Next Tor/Xor swap in N turns"
   counter in the side panel.
6. The game ends the instant a Sau is captured.
7. Use the **Game** menu to start a new game or save/load to a
   human-readable text file, and the **Edit** menu to undo/redo moves.
   Full rules are also available from **Help -> How to Play** inside the app.
8. Optionally, use the **Computer** menu to have the AI play RED or BLUE
   (or disable it for two human players), and pick a difficulty. The
   assignment explicitly makes a computer player optional — this one is a
   minimax search over material value, described further below.

## Project structure

```
src/com/kwazam/chess/
  Main.java                  entry point
  model/                     ALL game rules live here (no Swing imports)
  view/                      Swing rendering only (no game rules)
  controller/                translates UI events into model calls
docs/                        UML diagrams (PlantUML source) for the report
```

## Design patterns used

| Pattern | Where | Why |
|---|---|---|
| **MVC** | `model` / `view` / `controller` packages | Required by the assignment: swapping the GUI toolkit later would mean rewriting only `view`/`controller`. |
| **Strategy** | `MoveStrategy` and its implementations (`RamMoveStrategy`, `BizMoveStrategy`, `OrthogonalMoveStrategy`, `DiagonalMoveStrategy`, `SauMoveStrategy`) | Each piece is *composed* with the object that knows how it moves, instead of the model branching on piece type. This is also what makes it a one-line change for Tor/Xor to "become" a different piece: swap which subclass sits on the square. |
| **Template Method** | `LineMoveStrategy` | Tor and Xor share the identical "slide until blocked" scanning algorithm; only the direction vectors differ, supplied by `OrthogonalMoveStrategy`/`DiagonalMoveStrategy`. |
| **Observer** | `GameObserver`, implemented by `BoardView`, `StatusPanel`, `HistoryPanel`, `CapturedPanel` | `GameModel` never references Swing; it just calls `notifyObservers()` and every attached view repaints itself. |
| **Command** | `MoveCommand` | The Controller packages a move request as an object rather than calling the model directly, decoupling *what* triggered a move from *how* it's carried out. |
| **Memento** | `GameMemento` | Backs Undo/Redo with full state snapshots, which is what makes undo correct even across a global Tor/Xor transformation (a naive "just reverse the last move" approach gets this wrong). |
| **Factory Method** | `PieceFactory` | One place that knows "letter -> concrete Piece subclass", shared by board setup and the save-file loader. |
| **Singleton** | `ThemeManager`, `SoundPlayer` | View-layer, cross-cutting concerns (theme, sound) that every panel needs a consistent view of. |

`model.ai.MinimaxAI` implements the optional computer player as negamax
search with alpha-beta pruning over `model.ai.BoardEvaluator`'s material
score, sharing the same `GameRules.applyMove` the real game uses (via
`Board.deepCopy()` scratch boards) so the AI's simulation can never
diverge from actual game rules. It runs off the Swing event thread inside
`GameController` (a `SwingWorker`) so searching never freezes the UI, and
is only ever triggered after a real move (human move, new game, or load)
— never after undo/redo, so rewinding the game isn't immediately undone
by the computer replaying its move.

`GameModel`, `Board`, and every `Piece` subclass contain **zero** Swing
imports — the entire rules engine could be reused unchanged behind a
different UI (e.g. a text console or Android view).

## What's different about this implementation

A few things beyond the baseline requirements, aimed at both usability and
demonstrating the transformation mechanic clearly rather than leaving it
as a hidden surprise:

- **Custom piece artwork with a graceful fallback**: `assets/pieces/`
  holds a PNG per color/type, loaded by `PieceImageLoader` and drawn by
  `PieceRenderer`. If that folder is ever missing or moved, the game
  doesn't break — it just falls back to `PieceRenderer`'s own hand-drawn
  vector glyph for that piece, unnoticed unless you go looking.
- **Click-to-move and drag-and-drop, both at once**: dragging a piece onto
  a highlighted square is handled entirely inside `BoardView` by replaying
  the exact same `SquareClickListener` call a second click would have
  made — the Controller and Model can't tell a drag from two clicks, so
  neither needed to change to support it.
- **Undo/Redo** via a full Command + Memento stack (not required by the
  spec, but a natural showcase of the pattern list).
- **Live Tor/Xor transform countdown** in the status panel, so the
  signature rule is transparent instead of a "gotcha".
- **Direction-aware Ram icon**: each Ram is drawn with a small arrow
  showing which way it will move next, which visibly flips once it
  bounces off the board edge — a direct reflection of otherwise-invisible
  model state.
- **Move history log and captured-piece trays**, both derived live from
  the model's move list (so they can never drift out of sync, even across
  an undo).
- **Procedurally generated sound effects** (move/capture/win/error) via
  raw PCM synthesis — no bundled audio files, so the project has zero
  binary assets.
- **Light/dark theme toggle**, applied consistently across every panel via
  a single `ThemeManager` Singleton.
- **Human-readable save format with a legend**, including the one piece of
  state a naive save/load implementation typically forgets: each Ram's
  current bounce direction (not derivable from the board alone).

## Assumptions made

The brief doesn't specify who moves first — this implementation has BLUE
move first (the side closer to a seated player, matching most physical
board game conventions). It also doesn't specify whether the Tor/Xor
transformation is per-piece (counted from when each piece last
transformed) or global; this implementation follows the assignment's own
clarifying sentence literally: *"After 2 turns... all Tor pieces will turn
into Xor pieces, and all Xor pieces will turn into Tor pieces"* — i.e. a
single synchronized swap of every Tor/Xor on the board every 2 turns.

## Report deliverables not included here

Per the assignment, the submission also needs a written report (team
header, UML Class Diagram, Use Case Diagram, Sequence Diagrams, and User
Documentation). Starting points for the diagrams are in `docs/*.puml`
(PlantUML source — render with the PlantUML VS Code extension or
https://www.plantuml.com/plantuml) and should be reconciled with your
final code and completed with your team's details before submission.
