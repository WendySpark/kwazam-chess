package com.kwazam.chess.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Movement rule for the Ram piece: exactly one step in its current
 * forward direction. The direction itself is stateful and lives on the
 * {@link Ram} instance (it flips permanently once the Ram reaches the far
 * edge of the board); this strategy only *reads* that state to compute the
 * single candidate destination, it never mutates it. The actual flip is
 * committed by {@link Ram#onMoveExecuted} only once the move is really
 * played, so simply asking for legal moves (e.g. to paint a highlight)
 * never has a side effect.
 */
public final class RamMoveStrategy implements MoveStrategy {

    public static final RamMoveStrategy INSTANCE = new RamMoveStrategy();

    private RamMoveStrategy() {
    }

    @Override
    public List<Position> getLegalMoves(Piece piece, Board board) {
        List<Position> moves = new ArrayList<>();
        Ram ram = (Ram) piece;
        int direction = ram.effectiveDirection(board);
        Position dest = ram.getPosition().offset(direction, 0);
        if (board.isInBounds(dest)) {
            Piece occupant = board.getPieceAt(dest);
            if (occupant == null || occupant.getColor() != ram.getColor()) {
                moves.add(dest);
            }
        }
        return moves;
    }
}
