package com.kwazam.chess.model;

/**
 * The Ram piece: advances one step in its forward direction each move and
 * cannot skip over other pieces. When it reaches the far edge of the
 * board it turns around and heads back the other way for the rest of the
 * game (and can turn around again at the opposite edge, and so on).
 */
public class Ram extends Piece {

    /** +1 means moving toward higher row indices, -1 toward lower. */
    private int direction;

    public Ram(PieceColor color, Position position) {
        this(color, position, color == PieceColor.RED ? 1 : -1);
    }

    /** Constructor used when the direction state must be restored exactly (copy/load). */
    public Ram(PieceColor color, Position position, int direction) {
        super(color, position, RamMoveStrategy.INSTANCE);
        this.direction = direction;
    }

    public int getDirection() {
        return direction;
    }

    /**
     * The direction this Ram will actually move on its next move, taking
     * into account whether it is currently sitting on the edge it must
     * bounce off of. Does not mutate any state - see {@link RamMoveStrategy}.
     */
    public int effectiveDirection(Board board) {
        int lastRow = board.getRows() - 1;
        boolean atForwardEdge = (direction == 1 && position.getRow() == lastRow)
                || (direction == -1 && position.getRow() == 0);
        return atForwardEdge ? -direction : direction;
    }

    @Override
    public void onMoveExecuted(Position from, Position to) {
        // Commit whichever direction was actually used to make this move,
        // so a bounce off the edge is remembered for every move after it.
        this.direction = Integer.signum(to.getRow() - from.getRow());
    }

    @Override
    public char getSymbol() {
        return 'R';
    }

    @Override
    public String getTypeName() {
        return "Ram";
    }

    @Override
    public Piece copy() {
        return new Ram(color, position, direction);
    }
}
