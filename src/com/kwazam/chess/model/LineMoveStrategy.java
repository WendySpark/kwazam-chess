package com.kwazam.chess.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Template Method: factors out the "slide along a set of directions until
 * blocked, off-board, or capturing an enemy" scan shared by the Tor
 * (orthogonal) and Xor (diagonal) pieces. Subclasses only supply which
 * direction vectors apply; the scanning algorithm itself lives here once.
 */
public abstract class LineMoveStrategy implements MoveStrategy {

    /** The (dRow, dCol) unit vectors this piece may slide along. */
    protected abstract int[][] getDirections();

    @Override
    public List<Position> getLegalMoves(Piece piece, Board board) {
        List<Position> moves = new ArrayList<>();
        for (int[] d : getDirections()) {
            Position cursor = piece.getPosition();
            while (true) {
                cursor = cursor.offset(d[0], d[1]);
                if (!board.isInBounds(cursor)) {
                    break;
                }
                Piece occupant = board.getPieceAt(cursor);
                if (occupant == null) {
                    moves.add(cursor);
                    continue;
                }
                if (occupant.getColor() != piece.getColor()) {
                    moves.add(cursor);
                }
                break; // blocked either way - cannot skip over pieces
            }
        }
        return moves;
    }
}
