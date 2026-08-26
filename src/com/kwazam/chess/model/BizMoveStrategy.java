package com.kwazam.chess.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Movement rule for the Biz piece: a 3x2 L-shape in any orientation
 * (like a chess knight). Biz is the only piece allowed to skip over
 * other pieces, so unlike {@link LineMoveStrategy} this does not scan a
 * path - it only checks the eight fixed landing squares.
 */
public final class BizMoveStrategy implements MoveStrategy {

    public static final BizMoveStrategy INSTANCE = new BizMoveStrategy();

    private static final int[][] OFFSETS = {
        {1, 2}, {1, -2}, {-1, 2}, {-1, -2},
        {2, 1}, {2, -1}, {-2, 1}, {-2, -1}
    };

    private BizMoveStrategy() {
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
