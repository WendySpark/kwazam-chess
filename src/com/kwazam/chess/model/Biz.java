package com.kwazam.chess.model;

/** The Biz piece: moves in an L-shape and is the only piece that may skip over others. */
public class Biz extends Piece {

    public Biz(PieceColor color, Position position) {
        super(color, position, BizMoveStrategy.INSTANCE);
    }

    @Override
    public char getSymbol() {
        return 'B';
    }

    @Override
    public String getTypeName() {
        return "Biz";
    }

    @Override
    public Piece copy() {
        return new Biz(color, position);
    }
}
