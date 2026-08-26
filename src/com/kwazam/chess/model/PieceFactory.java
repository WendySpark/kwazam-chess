package com.kwazam.chess.model;

/**
 * Factory Method pattern: centralizes construction of every piece type
 * behind a single entry point keyed by its save-file letter, so both the
 * initial board setup and the load-game parser share one place that knows
 * "letter -> concrete Piece subclass".
 */
public final class PieceFactory {

    private PieceFactory() {
    }

    /** Creates a fresh piece of the given type (its default, non-bounced direction for Ram). */
    public static Piece createPiece(char typeSymbol, PieceColor color, Position position) {
        switch (Character.toUpperCase(typeSymbol)) {
            case 'R':
                return new Ram(color, position);
            case 'B':
                return new Biz(color, position);
            case 'T':
                return new Tor(color, position);
            case 'X':
                return new Xor(color, position);
            case 'S':
                return new Sau(color, position);
            default:
                throw new IllegalArgumentException("Unknown piece symbol: " + typeSymbol);
        }
    }
}
