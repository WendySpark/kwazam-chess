package com.kwazam.chess.model.ai;

import com.kwazam.chess.model.Biz;
import com.kwazam.chess.model.Board;
import com.kwazam.chess.model.Piece;
import com.kwazam.chess.model.PieceColor;
import com.kwazam.chess.model.Ram;
import com.kwazam.chess.model.Sau;
import com.kwazam.chess.model.Tor;
import com.kwazam.chess.model.Xor;

/**
 * Static evaluation used at the leaves of {@link MinimaxAI}'s search: a
 * simple material count (own piece values minus the opponent's), which is
 * enough for minimax to already avoid hanging pieces and take free
 * captures a few moves out, without needing a hand-tuned positional score.
 */
public final class BoardEvaluator {

    /** Returned in place of a static evaluation once a Sau has actually been captured. */
    public static final int WIN_SCORE = 1_000_000;

    private BoardEvaluator() {
    }

    /** Positive if {@code forColor} is materially ahead, negative if behind. */
    public static int evaluate(Board board, PieceColor forColor) {
        int score = 0;
        for (Piece piece : board.getAllPieces()) {
            int sign = (piece.getColor() == forColor) ? 1 : -1;
            score += sign * pieceValue(piece);
        }
        return score;
    }

    private static int pieceValue(Piece piece) {
        if (piece instanceof Sau) {
            return 10_000;
        }
        if (piece instanceof Tor || piece instanceof Xor) {
            return 50;
        }
        if (piece instanceof Biz) {
            return 30;
        }
        if (piece instanceof Ram) {
            return 10;
        }
        return 0;
    }
}
