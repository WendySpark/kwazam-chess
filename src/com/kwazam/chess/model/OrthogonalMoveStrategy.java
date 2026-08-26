package com.kwazam.chess.model;

/** Movement rule for the Tor piece: any distance, horizontal or vertical. */
public final class OrthogonalMoveStrategy extends LineMoveStrategy {

    /** Shared stateless instance - every Tor reuses this one strategy object. */
    public static final OrthogonalMoveStrategy INSTANCE = new OrthogonalMoveStrategy();

    private static final int[][] DIRECTIONS = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };

    private OrthogonalMoveStrategy() {
    }

    @Override
    protected int[][] getDirections() {
        return DIRECTIONS;
    }
}
