package com.kwazam.chess.model;

/** The Sau piece: moves one step in any direction. The game ends when a Sau is captured. */
public class Sau extends Piece {

    public Sau(PieceColor color, Position position) {
        super(color, position, SauMoveStrategy.INSTANCE);
    }

    @Override
    public char getSymbol() {
        return 'S';
    }

    @Override
    public String getTypeName() {
        return "Sau";
    }

    @Override
    public Piece copy() {
        return new Sau(color, position);
    }
}
