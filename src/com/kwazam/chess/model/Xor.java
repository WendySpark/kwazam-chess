package com.kwazam.chess.model;

/**
 * The Xor piece: slides diagonally any distance. Every Xor on the board
 * transforms into a {@link Tor} (and vice versa) every 2 full turns - see
 * {@link Board#transformTorXor()} and {@link GameModel#makeMove}.
 */
public class Xor extends Piece {

    public Xor(PieceColor color, Position position) {
        super(color, position, DiagonalMoveStrategy.INSTANCE);
    }

    @Override
    public char getSymbol() {
        return 'X';
    }

    @Override
    public String getTypeName() {
        return "Xor";
    }

    @Override
    public Piece copy() {
        return new Xor(color, position);
    }
}
