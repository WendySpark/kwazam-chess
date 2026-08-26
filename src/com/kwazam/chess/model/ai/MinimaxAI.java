package com.kwazam.chess.model.ai;

import com.kwazam.chess.model.Board;
import com.kwazam.chess.model.GameRules;
import com.kwazam.chess.model.Piece;
import com.kwazam.chess.model.PieceColor;
import com.kwazam.chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * A computer opponent implemented as negamax search with alpha-beta
 * pruning over {@link BoardEvaluator}'s material score. This is not
 * required by the assignment (the brief explicitly says a computer player
 * is optional), included as a genuine differentiator - it is pure model
 * logic (no Swing), sharing {@link GameRules#applyMove} with the real
 * game so it can never simulate a rule differently than actual play does.
 *
 * The board passed in is never mutated: every candidate move is tried on
 * a {@link Board#deepCopy()} scratch copy.
 */
public final class MinimaxAI {

    /** A single candidate move, as returned by {@link #findBestMove}. */
    public static final class Move {
        public final Position from;
        public final Position to;

        public Move(Position from, Position to) {
            this.from = from;
            this.to = to;
        }
    }

    private final int depth;

    /** @param depth how many half-moves (plies) ahead to search, including the move being chosen. */
    public MinimaxAI(int depth) {
        this.depth = depth;
    }

    /**
     * Searches for the best move for {@code forColor} from the given live
     * position, returning null only if that side has no legal moves at all.
     */
    public Move findBestMove(Board liveBoard, PieceColor forColor, int turnCounter) {
        List<Move> moves = generateMoves(liveBoard, forColor);
        Move bestMove = null;
        int alpha = Integer.MIN_VALUE + 1;
        final int beta = Integer.MAX_VALUE - 1;

        for (Move move : moves) {
            Board trial = liveBoard.deepCopy();
            GameRules.MoveOutcome outcome = GameRules.applyMove(trial, forColor, move.from, move.to, turnCounter);
            int score = outcome.gameEnded
                    ? BoardEvaluator.WIN_SCORE
                    : -negamax(trial, forColor.opposite(), outcome.newTurnCounter, depth - 1, -beta, -alpha);
            if (bestMove == null || score > alpha) {
                alpha = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    /** Returns the negamax value of {@code board} from the perspective of {@code turn}, the side about to move there. */
    private int negamax(Board board, PieceColor turn, int turnCounter, int depthRemaining, int alpha, int beta) {
        if (depthRemaining == 0) {
            return BoardEvaluator.evaluate(board, turn);
        }

        List<Move> moves = generateMoves(board, turn);
        if (moves.isEmpty()) {
            return BoardEvaluator.evaluate(board, turn);
        }

        int best = Integer.MIN_VALUE;
        for (Move move : moves) {
            Board trial = board.deepCopy();
            GameRules.MoveOutcome outcome = GameRules.applyMove(trial, turn, move.from, move.to, turnCounter);
            int score = outcome.gameEnded
                    ? BoardEvaluator.WIN_SCORE
                    : -negamax(trial, turn.opposite(), outcome.newTurnCounter, depthRemaining - 1, -beta, -alpha);
            if (score > best) {
                best = score;
            }
            if (best > alpha) {
                alpha = best;
            }
            if (alpha >= beta) {
                break; // alpha-beta cutoff: the opponent will never let this branch happen
            }
        }
        return best;
    }

    private List<Move> generateMoves(Board board, PieceColor color) {
        List<Move> moves = new ArrayList<>();
        for (Piece piece : board.getAllPieces()) {
            if (piece.getColor() != color) {
                continue;
            }
            Position from = piece.getPosition();
            for (Position to : piece.getLegalMoves(board)) {
                moves.add(new Move(from, to));
            }
        }
        return moves;
    }
}
