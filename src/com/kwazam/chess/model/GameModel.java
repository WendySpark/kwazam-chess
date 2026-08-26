package com.kwazam.chess.model;

import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * The Model in MVC: the single source of truth for a Kwazam Chess game and
 * the only class in the whole project allowed to change the board or decide
 * whether a move is legal. Views and Controllers only ever call methods on
 * this class (or read-only query methods on {@link Piece}/{@link Board}) -
 * none of them contain rule logic themselves.
 *
 * Design patterns rooted here: Observer (notifies attached views), Memento
 * (undo/redo via {@link GameMemento}), and Factory Method (board setup via
 * {@link PieceFactory}).
 */
public class GameModel {

    /** By convention BLUE (the side nearer the human "south" of the board) moves first. */
    private static final PieceColor FIRST_TURN = PieceColor.BLUE;

    private Board board;
    private PieceColor currentTurn;
    private int turnCounter; // counts completed full turns (blue+red) toward the next Tor/Xor swap
    private GameStatus status;
    private final List<MoveRecord> moveHistory = new ArrayList<>();
    private final List<GameObserver> observers = new ArrayList<>();
    private final Deque<GameMemento> undoStack = new ArrayDeque<>();
    private final Deque<GameMemento> redoStack = new ArrayDeque<>();

    public GameModel() {
        startNewGame();
    }

    /** Resets to the standard Kwazam Chess starting position. */
    public void startNewGame() {
        board = new Board();
        setupInitialPosition(board);
        currentTurn = FIRST_TURN;
        turnCounter = 0;
        status = GameStatus.IN_PROGRESS;
        moveHistory.clear();
        undoStack.clear();
        redoStack.clear();
        notifyObservers();
    }

    private static void setupInitialPosition(Board board) {
        // Red home row (top): Tor, Biz, Sau, Biz, Xor
        board.placePiece(PieceFactory.createPiece('T', PieceColor.RED, new Position(0, 0)));
        board.placePiece(PieceFactory.createPiece('B', PieceColor.RED, new Position(0, 1)));
        board.placePiece(PieceFactory.createPiece('S', PieceColor.RED, new Position(0, 2)));
        board.placePiece(PieceFactory.createPiece('B', PieceColor.RED, new Position(0, 3)));
        board.placePiece(PieceFactory.createPiece('X', PieceColor.RED, new Position(0, 4)));
        // Red Ram row
        for (int c = 0; c < Board.COLS; c++) {
            board.placePiece(PieceFactory.createPiece('R', PieceColor.RED, new Position(1, c)));
        }
        // Blue Ram row
        for (int c = 0; c < Board.COLS; c++) {
            board.placePiece(PieceFactory.createPiece('R', PieceColor.BLUE, new Position(Board.ROWS - 2, c)));
        }
        // Blue home row (bottom): Xor, Biz, Sau, Biz, Tor
        board.placePiece(PieceFactory.createPiece('X', PieceColor.BLUE, new Position(Board.ROWS - 1, 0)));
        board.placePiece(PieceFactory.createPiece('B', PieceColor.BLUE, new Position(Board.ROWS - 1, 1)));
        board.placePiece(PieceFactory.createPiece('S', PieceColor.BLUE, new Position(Board.ROWS - 1, 2)));
        board.placePiece(PieceFactory.createPiece('B', PieceColor.BLUE, new Position(Board.ROWS - 1, 3)));
        board.placePiece(PieceFactory.createPiece('T', PieceColor.BLUE, new Position(Board.ROWS - 1, 4)));
    }

    /**
     * Attempts to move the piece at {@code from} to {@code to} on behalf of
     * whichever color's turn it currently is. On success: applies the move,
     * checks for the Tor/Xor global transformation, checks for a win,
     * switches turns, and notifies observers. On failure: throws without
     * changing any state.
     */
    public void makeMove(Position from, Position to) throws IllegalMoveException {
        if (status != GameStatus.IN_PROGRESS) {
            throw new IllegalMoveException("The game is already over.");
        }
        Piece piece = board.getPieceAt(from);
        if (piece == null) {
            throw new IllegalMoveException("There is no piece at " + from + ".");
        }
        if (piece.getColor() != currentTurn) {
            throw new IllegalMoveException("It is " + currentTurn + "'s turn.");
        }
        if (!piece.isLegalMove(board, to)) {
            throw new IllegalMoveException(piece.getTypeName() + " cannot move to " + to + ".");
        }

        undoStack.push(GameMemento.capture(this));
        redoStack.clear();

        String movedType = piece.getTypeName();
        Piece captured = board.movePiece(from, to);

        boolean transformedThisTurn = false;
        if (currentTurn == PieceColor.RED) {
            // Red completing its move finishes one full turn (blue + red).
            turnCounter++;
            if (turnCounter >= 2) {
                board.transformTorXor();
                turnCounter = 0;
                transformedThisTurn = true;
            }
        }

        moveHistory.add(new MoveRecord(moveHistory.size() + 1, currentTurn, movedType, from, to,
                captured, transformedThisTurn));

        if (captured instanceof Sau) {
            status = (currentTurn == PieceColor.RED) ? GameStatus.RED_WINS : GameStatus.BLUE_WINS;
        }

        if (status == GameStatus.IN_PROGRESS) {
            currentTurn = currentTurn.opposite();
        }

        notifyObservers();
    }

    /** Reverts the most recent move, if any. Returns false if there was nothing to undo. */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        redoStack.push(GameMemento.capture(this));
        undoStack.pop().restore(this);
        notifyObservers();
        return true;
    }

    /** Re-applies the most recently undone move, if any. Returns false if there was nothing to redo. */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        undoStack.push(GameMemento.capture(this));
        redoStack.pop().restore(this);
        notifyObservers();
        return true;
    }

    /** Package-visible restore point used by {@link GameMemento} and {@link GameFileManager}. */
    void restoreState(Board board, PieceColor currentTurn, int turnCounter, GameStatus status, List<MoveRecord> history) {
        this.board = board;
        this.currentTurn = currentTurn;
        this.turnCounter = turnCounter;
        this.status = status;
        this.moveHistory.clear();
        this.moveHistory.addAll(history);
    }

    public void saveToFile(File file) throws IOException {
        GameFileManager.save(this, file);
    }

    public void loadFromFile(File file) throws IOException {
        GameFileManager.load(this, file);
        undoStack.clear();
        redoStack.clear();
        notifyObservers();
    }

    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (GameObserver o : new ArrayList<>(observers)) {
            o.onGameStateChanged(this);
        }
    }

    public Board getBoard() {
        return board;
    }

    public PieceColor getCurrentTurn() {
        return currentTurn;
    }

    public int getTurnCounter() {
        return turnCounter;
    }

    /** How many more full turns remain before the next global Tor/Xor swap. */
    public int getTurnsUntilTransform() {
        return 2 - turnCounter;
    }

    public GameStatus getStatus() {
        return status;
    }

    public List<MoveRecord> getMoveHistory() {
        return moveHistory;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}
