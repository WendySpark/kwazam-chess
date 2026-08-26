package com.kwazam.chess.model;

/**
 * Immutable log entry describing one completed move. Used by the View to
 * render the move-history panel and to derive each side's captured-pieces
 * tray, and by save files to keep a readable audit trail.
 */
public final class MoveRecord {

    private final int moveNumber;
    private final PieceColor mover;
    private final String pieceType;
    private final Position from;
    private final Position to;
    private final String capturedType; // null if nothing was captured
    private final PieceColor capturedColor;
    private final boolean triggeredTransform;

    public MoveRecord(int moveNumber, PieceColor mover, String pieceType, Position from, Position to,
                       Piece captured, boolean triggeredTransform) {
        this.moveNumber = moveNumber;
        this.mover = mover;
        this.pieceType = pieceType;
        this.from = from;
        this.to = to;
        this.capturedType = captured == null ? null : captured.getTypeName();
        this.capturedColor = captured == null ? null : captured.getColor();
        this.triggeredTransform = triggeredTransform;
    }

    public PieceColor getMover() {
        return mover;
    }

    public String getPieceType() {
        return pieceType;
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public boolean hasCapture() {
        return capturedType != null;
    }

    public String getCapturedType() {
        return capturedType;
    }

    public PieceColor getCapturedColor() {
        return capturedColor;
    }

    public boolean isTriggeredTransform() {
        return triggeredTransform;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(moveNumber).append(". ").append(mover).append(' ').append(pieceType)
          .append(' ').append(from).append(" -> ").append(to);
        if (hasCapture()) {
            sb.append(" (captures ").append(capturedColor).append(' ').append(capturedType).append(')');
        }
        if (triggeredTransform) {
            sb.append(" [Tor/Xor transform!]");
        }
        return sb.toString();
    }
}
