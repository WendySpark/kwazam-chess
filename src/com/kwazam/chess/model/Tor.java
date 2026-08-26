package com.kwazam.chess.model;

/**
 * The Tor piece: slides orthogonally any distance. Every Tor on the board
 * transforms into a {@link Xor} (and vice versa) every 2 full turns - see
 * {@link Board#transformTorXor()} and {@link GameModel#makeMove}.
 */
public class Tor extends Piece {

    public Tor(PieceColor color, Position position) {
        super(color, position, OrthogonalMoveStrategy.INSTANCE);
    }

    @Override
    public char getSymbol() {
        return 'T';
    }

    @Override
    public String getTypeName() {
        return "Tor";
    }

    @Override
    public Piece copy() {
        return new Tor(color, position);
    }
}
