package com.kwazam.chess.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Memento pattern: an opaque, immutable snapshot of everything needed to
 * restore a {@link GameModel} to an earlier point - board layout (including
 * each Ram's bounce direction), whose turn it is, the Tor/Xor transform
 * counter, game status, and move history. This is what makes Undo/Redo
 * correct even across a Tor<->Xor transformation, which a naive "just undo
 * the last move" approach would get wrong.
 */
public final class GameMemento {

    private final Board board;
    private final PieceColor currentTurn;
    private final int turnCounter;
    private final GameStatus status;
    private final List<MoveRecord> history;

    private GameMemento(Board board, PieceColor currentTurn, int turnCounter,
                         GameStatus status, List<MoveRecord> history) {
        this.board = board;
        this.currentTurn = currentTurn;
        this.turnCounter = turnCounter;
        this.status = status;
        this.history = history;
    }

    /** Captures the current state of the given model. */
    public static GameMemento capture(GameModel model) {
        return new GameMemento(
                model.getBoard().deepCopy(),
                model.getCurrentTurn(),
                model.getTurnCounter(),
                model.getStatus(),
                new ArrayList<>(model.getMoveHistory()));
    }

    /** Restores the given model to exactly the state captured earlier. */
    public void restore(GameModel model) {
        model.restoreState(board.deepCopy(), currentTurn, turnCounter, status, new ArrayList<>(history));
    }
}
