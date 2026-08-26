package com.kwazam.chess.model;

import java.util.List;

/**
 * Strategy pattern: encapsulates how a piece type computes its legal
 * destination squares. Each {@link Piece} is composed with one
 * MoveStrategy instance, so movement rules vary by delegation rather than
 * by branching on piece type (no switch/if-chain in the model's core loop).
 */
public interface MoveStrategy {

    /**
     * Returns every square the given piece could legally move or capture
     * to on the given board, ignoring whose turn it is (turn ownership is
     * checked by {@link GameModel}, not here).
     */
    List<Position> getLegalMoves(Piece piece, Board board);
}
