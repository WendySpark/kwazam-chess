package com.kwazam.chess.model;

/** The two sides in a Kwazam Chess game. */
public enum PieceColor {
    RED,
    BLUE;

    /** Returns the opposing color. */
    public PieceColor opposite() {
        return this == RED ? BLUE : RED;
    }
}
