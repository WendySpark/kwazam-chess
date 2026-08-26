package com.kwazam.chess.model;

/**
 * Immutable value object representing a single square on the board by
 * (row, col). Row 0 is the RED home row; row {@link Board#ROWS}-1 is the
 * BLUE home row. Used as the currency of every move/query in the model so
 * the View and Controller never need to reason about raw ints.
 */
public final class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    /** Returns a new Position offset by the given row/col delta. */
    public Position offset(int dRow, int dCol) {
        return new Position(row + dRow, col + dCol);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Position)) return false;
        Position p = (Position) o;
        return row == p.row && col == p.col;
    }

    @Override
    public int hashCode() {
        return row * 31 + col;
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
