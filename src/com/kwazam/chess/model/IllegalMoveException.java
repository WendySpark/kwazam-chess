package com.kwazam.chess.model;

/**
 * Thrown by {@link GameModel#makeMove} when a requested move violates the
 * rules of Kwazam Chess. Checked, so the Controller is forced to handle it
 * (typically by showing the reason to the user) rather than letting an
 * invalid move silently corrupt the board.
 */
public class IllegalMoveException extends Exception {
    public IllegalMoveException(String message) {
        super(message);
    }
}
