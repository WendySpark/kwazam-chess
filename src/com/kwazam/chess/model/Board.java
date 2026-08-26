package com.kwazam.chess.model;

import java.util.ArrayList;
import java.util.List;

/**
 * The 5x8 grid of squares. Board owns no game rules of its own beyond
 * bounds-checking and the mechanics of relocating/transforming pieces -
 * deciding whether a move is *allowed* is the job of {@link Piece} /
 * {@link MoveStrategy}; deciding whose *turn* it is and what happens as a
 * consequence (transformation, win) is the job of {@link GameModel}.
 */
public class Board {

    public static final int ROWS = 8;
    public static final int COLS = 5;

    private final Piece[][] grid = new Piece[ROWS][COLS];

    public int getRows() {
        return ROWS;
    }

    public int getCols() {
        return COLS;
    }

    public boolean isInBounds(Position p) {
        return p.getRow() >= 0 && p.getRow() < ROWS && p.getCol() >= 0 && p.getCol() < COLS;
    }

    public Piece getPieceAt(Position p) {
        return grid[p.getRow()][p.getCol()];
    }

    public boolean isEmpty(Position p) {
        return isInBounds(p) && getPieceAt(p) == null;
    }

    /** Places a piece directly onto the board (used only during setup/loading). */
    public void placePiece(Piece piece) {
        grid[piece.getPosition().getRow()][piece.getPosition().getCol()] = piece;
    }

    public void clearSquare(Position p) {
        grid[p.getRow()][p.getCol()] = null;
    }

    /**
     * Relocates the piece at {@code from} to {@code to}, returning whatever
     * piece previously occupied {@code to} (or null). Does not validate the
     * move - callers must have already confirmed legality.
     */
    public Piece movePiece(Position from, Position to) {
        Piece piece = grid[from.getRow()][from.getCol()];
        Piece captured = grid[to.getRow()][to.getCol()];
        grid[from.getRow()][from.getCol()] = null;
        grid[to.getRow()][to.getCol()] = piece;
        piece.setPosition(to);
        piece.onMoveExecuted(from, to);
        return captured;
    }

    /**
     * Applies the signature Kwazam Chess rule: every Tor on the board
     * becomes a Xor and every Xor becomes a Tor, simultaneously. Implemented
     * by swapping in a freshly-constructed piece of the opposite type on
     * the same square (rather than mutable "piece type" state) so the
     * subclassing/polymorphism story for Piece stays clean.
     */
    public void transformTorXor() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Piece p = grid[r][c];
                if (p instanceof Tor) {
                    grid[r][c] = new Xor(p.getColor(), p.getPosition());
                } else if (p instanceof Xor) {
                    grid[r][c] = new Tor(p.getColor(), p.getPosition());
                }
            }
        }
    }

    /** True if the given color still has a Sau somewhere on the board. */
    public boolean hasSau(PieceColor color) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Piece p = grid[r][c];
                if (p instanceof Sau && p.getColor() == color) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<Piece> getAllPieces() {
        List<Piece> pieces = new ArrayList<>();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] != null) {
                    pieces.add(grid[r][c]);
                }
            }
        }
        return pieces;
    }

    /** Deep copy - every piece is cloned so mutating the copy never affects this board. Used for undo/redo (Memento). */
    public Board deepCopy() {
        Board copy = new Board();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] != null) {
                    copy.grid[r][c] = grid[r][c].copy();
                }
            }
        }
        return copy;
    }
}
