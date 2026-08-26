package com.kwazam.chess.controller;

import com.kwazam.chess.model.Board;
import com.kwazam.chess.model.GameModel;
import com.kwazam.chess.model.GameObserver;
import com.kwazam.chess.model.GameStatus;
import com.kwazam.chess.model.IllegalMoveException;
import com.kwazam.chess.model.Piece;
import com.kwazam.chess.model.PieceColor;
import com.kwazam.chess.model.Position;
import com.kwazam.chess.model.ai.MinimaxAI;
import com.kwazam.chess.view.BoardView;
import com.kwazam.chess.view.SoundPlayer;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * The Controller in MVC. Translates raw UI events (a clicked square, a
 * clicked menu item) into calls on {@link GameModel}. Contains
 * interaction/orchestration logic only - every rule about what is or is
 * not a legal move lives in the model, never here.
 */
public class GameController implements SquareClickListener, GameObserver {

    private final GameModel model;
    private final BoardView boardView;
    private final Component dialogParent;
    private GameStatus lastAnnouncedStatus = GameStatus.IN_PROGRESS;

    /** null = both sides are human. Otherwise the color the {@link MinimaxAI} plays for. */
    private PieceColor computerColor;
    private MinimaxAI ai = new MinimaxAI(3);
    private boolean aiThinking;

    public GameController(GameModel model, BoardView boardView, Component dialogParent) {
        this.model = model;
        this.boardView = boardView;
        this.dialogParent = dialogParent;
        model.addObserver(this);
    }

    @Override
    public void onSquareClicked(Position clicked) {
        if (model.getStatus() != GameStatus.IN_PROGRESS) {
            return;
        }
        if (model.getCurrentTurn() == computerColor) {
            return; // it's the computer's turn - ignore clicks until it has moved
        }

        Position selected = boardView.getSelectedPosition();

        if (selected == null) {
            trySelect(clicked);
            return;
        }

        if (selected.equals(clicked)) {
            boardView.clearSelection();
            return;
        }

        if (boardView.getHighlightedMoves().contains(clicked)) {
            try {
                new MoveCommand(model, selected, clicked).execute();
                SoundPlayer.getInstance().playMove();
                maybeTriggerComputerMove();
            } catch (IllegalMoveException ex) {
                SoundPlayer.getInstance().playError();
                JOptionPane.showMessageDialog(dialogParent, ex.getMessage(), "Illegal move",
                        JOptionPane.WARNING_MESSAGE);
            }
            boardView.clearSelection();
            return;
        }

        // Clicked a different square that wasn't a legal destination: try reselecting it instead.
        trySelect(clicked);
    }

    private void trySelect(Position pos) {
        Piece piece = model.getBoard().getPieceAt(pos);
        if (piece != null && piece.getColor() == model.getCurrentTurn()) {
            List<Position> legal = piece.getLegalMoves(model.getBoard());
            boardView.setSelection(pos, legal);
        } else {
            boardView.clearSelection();
        }
    }

    public void newGame() {
        int choice = JOptionPane.showConfirmDialog(dialogParent, "Start a new game? Any unsaved progress will be lost.",
                "New Game", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            model.startNewGame();
            maybeTriggerComputerMove();
        }
    }

    /** @param color the side the computer should play, or null to disable it (both sides human). */
    public void setComputerOpponent(PieceColor color) {
        this.computerColor = color;
        boardView.clearSelection();
        maybeTriggerComputerMove();
    }

    /** @param depth half-moves (plies) the AI looks ahead; higher is stronger but slower. */
    public void setDifficulty(int depth) {
        this.ai = new MinimaxAI(depth);
    }

    /**
     * If it is now the computer's turn, asks {@link MinimaxAI} for a move on
     * a background thread (so the UI stays responsive) and plays it once
     * found. Only ever called right after a real, forward-moving action
     * (a human move, a new game, or a load) - never from undo/redo, so
     * rewinding the game is never immediately undone by the computer
     * replaying its move.
     */
    private void maybeTriggerComputerMove() {
        if (aiThinking || model.getStatus() != GameStatus.IN_PROGRESS || model.getCurrentTurn() != computerColor) {
            return;
        }
        aiThinking = true;
        Board snapshot = model.getBoard();
        PieceColor color = computerColor;
        int turnCounterSnapshot = model.getTurnCounter();
        MinimaxAI searchEngine = ai;

        SwingWorker<MinimaxAI.Move, Void> worker = new SwingWorker<MinimaxAI.Move, Void>() {
            @Override
            protected MinimaxAI.Move doInBackground() {
                return searchEngine.findBestMove(snapshot, color, turnCounterSnapshot);
            }

            @Override
            protected void done() {
                aiThinking = false;
                try {
                    MinimaxAI.Move move = get();
                    if (move != null) {
                        new MoveCommand(model, move.from, move.to).execute();
                        SoundPlayer.getInstance().playMove();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialogParent, "Computer player failed to move: " + ex.getMessage(),
                            "Computer error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    public void undo() {
        if (!model.undo()) {
            JOptionPane.showMessageDialog(dialogParent, "Nothing to undo.", "Undo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void redo() {
        if (!model.redo()) {
            JOptionPane.showMessageDialog(dialogParent, "Nothing to redo.", "Redo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void saveGame() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("kwazam_save.txt"));
        if (chooser.showSaveDialog(dialogParent) == JFileChooser.APPROVE_OPTION) {
            try {
                model.saveToFile(chooser.getSelectedFile());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(dialogParent, "Could not save: " + ex.getMessage(),
                        "Save failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void loadGame() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(dialogParent) == JFileChooser.APPROVE_OPTION) {
            try {
                model.loadFromFile(chooser.getSelectedFile());
                boardView.clearSelection();
                maybeTriggerComputerMove();
            } catch (IOException | RuntimeException ex) {
                JOptionPane.showMessageDialog(dialogParent, "Could not load: " + ex.getMessage(),
                        "Load failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void onGameStateChanged(GameModel model) {
        GameStatus status = model.getStatus();
        if (status != GameStatus.IN_PROGRESS && status != lastAnnouncedStatus) {
            SoundPlayer.getInstance().playWin();
            String winner = status == GameStatus.RED_WINS ? "RED" : "BLUE";
            JOptionPane.showMessageDialog(dialogParent, winner + " wins! The opposing Sau has been captured.",
                    "Game Over", JOptionPane.INFORMATION_MESSAGE);
        }
        lastAnnouncedStatus = status;
    }
}
