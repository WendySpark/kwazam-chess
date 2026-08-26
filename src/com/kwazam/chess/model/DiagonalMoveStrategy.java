package com.kwazam.chess.model;

/** Movement rule for the Xor piece: any distance, diagonally. */
public final class DiagonalMoveStrategy extends LineMoveStrategy {

    /** Shared stateless instance - every Xor reuses this one strategy object. */
    public static final DiagonalMoveStrategy INSTANCE = new DiagonalMoveStrategy();

    private static final int[][] DIRECTIONS = { {1, 1}, {1, -1}, {-1, 1}, {-1, -1} };

    private DiagonalMoveStrategy() {
    }

    @Override
    protected int[][] getDirections() {
        return DIRECTIONS;
    }
}
