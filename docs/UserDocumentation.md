# Kwazam Chess - User Documentation

## Starting the game

Launch the program (see the main `README.md` for compile/run commands). A
window opens with the board on the left and a side panel (status, move
history, captured pieces) on the right.

## Playing a turn

1. The **status panel** at the top of the side panel shows whose turn it
   is, and a live countdown to the next Tor/Xor transformation.
2. Click one of your own pieces. Its legal destinations light up with
   small green dots.
3. Click one of the highlighted squares to move there, or click the piece
   again (or any non-highlighted square) to cancel the selection.
4. After a move, the board automatically flips so the other player now
   sees their own pieces nearest the bottom of the window.
5. If a move results in a capture, that piece appears in the **captured
   pieces** tray at the bottom of the side panel, and the move is logged in
   the **move history** panel above it.

## The Tor/Xor transformation

Every 2 full turns (one Blue move + one Red move counts as one turn), all
Tor pieces on the board turn into Xor pieces and vice versa, all at once.
Watch the "Next Tor/Xor swap in N turns" label to anticipate it.

## Ending the game

The game ends immediately when either side's Sau is captured. A dialog
announces the winner, and the board stops accepting further clicks until
a new game is started.

## Menu reference

- **Game -> New Game**: resets the board to the starting position (with a
  confirmation prompt).
- **Game -> Save Game...**: writes the current game to a plain text file
  you choose.
- **Game -> Load Game...**: restores a game from a previously saved file.
- **Game -> Exit**: closes the application (with a confirmation prompt).
- **Edit -> Undo / Redo**: steps backward/forward through the move
  history, including correctly reverting/reapplying Tor/Xor
  transformations.
- **View -> Dark Theme**: toggles a dark color scheme for the whole
  window.
- **View -> Sound Effects**: mutes/unmutes move, capture, win, and error
  tones.
- **Help -> How to Play**: shows the full rules inside the app.

## The save file format

Save files are plain text and can be opened in any text editor. The top
of the file always contains a legend explaining the format:

```
# Kwazam Chess save file
# Legend: uppercase = RED, lowercase = BLUE, . = empty
# R=Ram B=Biz T=Tor X=Xor S=Sau
CurrentTurn=BLUE
TurnCounter=1
Status=IN_PROGRESS
Board:
T B S B X
R R R R R
. . . . .
. . . . .
. . . . .
. . . . .
r r r r r
x b s b t
RamDirections:
1,0=DOWN
1,1=DOWN
...
END
```
