package com.kwazam.chess.model;

/**
 * Applies the consequences of a single move (relocation, the Tor/Xor
 * transform timer, and win detection) to a board. Factored out of
 * {@link GameModel#makeMove} so that the AI search in {@code model.ai} can
 * simulate moves on a scratch board using exactly the same rules the real
 * game uses, instead of a second, possibly-diverging copy of this logic.
 * Does not check legality - callers must have already confirmed the move
 * is legal.
 */
public final class GameRules {

    private GameRules() {
    }

    /** Outcome of applying one move: what was captured, the updated transform counter, and whether the game just ended. */
    public static final class MoveOutcome {
        public final Piece captured;
        public final int newTurnCounter;
        public final boolean transformed;
        public final boolean gameEnded;

        MoveOutcome(Piece captured, int newTurnCounter, boolean transformed, boolean gameEnded) {
            this.captured = captured;
            this.newTurnCounter = newTurnCounter;
            this.transformed = transformed;
            this.gameEnded = gameEnded;
        }
    }

    /**
     * Relocates the piece at {@code from} to {@code to} on {@code board},
     * then applies the global Tor/Xor swap if this move completes the 2nd
     * full turn, and reports whether a Sau was just captured.
     */
    public static MoveOutcome applyMove(Board board, PieceColor mover, Position from, Position to, int turnCounterBefore) {
        Piece captured = board.movePiece(from, to);

        int turnCounter = turnCounterBefore;
        boolean transformed = false;
        if (mover == PieceColor.RED) {
            turnCounter++;
            if (turnCounter >= 2) {
                board.transformTorXor();
                turnCounter = 0;
                transformed = true;
            }
        }

        boolean gameEnded = captured instanceof Sau;
        return new MoveOutcome(captured, turnCounter, transformed, gameEnded);
    }
}
