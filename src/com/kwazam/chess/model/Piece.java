package com.kwazam.chess.model;

import java.util.List;

/**
 * Base class for every game piece. Movement rules are not implemented here
 * via subclassing alone - each concrete piece is *composed* with a
 * {@link MoveStrategy} (Strategy pattern) so the piece hierarchy stays
 * about identity/state (color, position, transformation) while movement
 * logic is a separately swappable object. This is also what makes the
 * Tor/Xor transformation trivial: transforming a piece just means placing
 * a different Piece subclass (with a different strategy) on the same
 * square, nothing about Board or GameModel needs to know how either piece
 * moves.
 */
public abstract class Piece {

    protected final PieceColor color;
    protected Position position;
    protected final MoveStrategy moveStrategy;

    protected Piece(PieceColor color, Position position, MoveStrategy moveStrategy) {
        this.color = color;
        this.position = position;
        this.moveStrategy = moveStrategy;
    }

    public PieceColor getColor() {
        return color;
    }

    public Position getPosition() {
        return position;
    }

    /** Package-visible: only {@link Board} is allowed to relocate a piece. */
    void setPosition(Position position) {
        this.position = position;
    }

    /** Delegates to this piece's strategy - see {@link MoveStrategy}. */
    public List<Position> getLegalMoves(Board board) {
        return moveStrategy.getLegalMoves(this, board);
    }

    public boolean isLegalMove(Board board, Position destination) {
        return getLegalMoves(board).contains(destination);
    }

    /** Single uppercase letter used in the human-readable save format. */
    public abstract char getSymbol();

    /** Human-readable name shown in the UI and move log. */
    public abstract String getTypeName();

    /** Deep-copy this piece (used by {@link Board#deepCopy()} for the Memento pattern). */
    public abstract Piece copy();

    /**
     * Hook invoked by {@link Board#movePiece} immediately after this piece
     * is relocated from {@code from} to {@code to}. Most pieces ignore it;
     * {@link Ram} overrides it to commit its direction flip.
     */
    public void onMoveExecuted(Position from, Position to) {
        // no-op by default
    }
}
