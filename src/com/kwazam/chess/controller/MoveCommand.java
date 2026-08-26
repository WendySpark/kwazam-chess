package com.kwazam.chess.controller;

import com.kwazam.chess.model.GameModel;
import com.kwazam.chess.model.IllegalMoveException;
import com.kwazam.chess.model.Position;

/**
 * Command pattern: packages a single "move this piece here" request as an
 * object rather than an immediate method call. This is what lets
 * {@link GameController} treat every user action uniformly (build a
 * command, execute it, react to success/failure) and is the natural seam
 * for features like move queuing, logging, or networked play later,
 * without GameModel or the View needing to change at all.
 *
 * The actual ability to undo a move is provided by {@link GameModel}'s own
 * Memento-backed undo stack rather than by this class, since correctly
 * reverting the global Tor/Xor transformation needs a full state snapshot
 * rather than a simple inverse of one move.
 */
public final class MoveCommand {

    private final GameModel model;
    private final Position from;
    private final Position to;

    public MoveCommand(GameModel model, Position from, Position to) {
        this.model = model;
        this.from = from;
        this.to = to;
    }

    public void execute() throws IllegalMoveException {
        model.makeMove(from, to);
    }
}
