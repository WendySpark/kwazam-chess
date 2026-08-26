package com.kwazam.chess.model;

import java.util.ArrayList;
import java.util.List;

/** Movement rule for the Sau piece: exactly one step in any of 8 directions. */
public final class SauMoveStrategy implements MoveStrategy {

    public static final SauMoveStrategy INSTANCE = new SauMoveStrategy();

    private static final int[][] OFFSETS = {
        {1, 0}, {-1, 0}, {0, 1}, {0, -1},
        {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    private SauMoveStrategy() {
    }

    @Override
    public List<Position> getLegalMoves(Piece piece, Board board) {
        List<Position> moves = new ArrayList<>();
        for (int[] o : OFFSETS) {
            Position dest = piece.getPosition().offset(o[0], o[1]);
            if (!board.isInBounds(dest)) {
                continue;
            }
            Piece occupant = board.getPieceAt(dest);
            if (occupant == null || occupant.getColor() != piece.getColor()) {
                moves.add(dest);
            }
        }
        return moves;
    }
}
