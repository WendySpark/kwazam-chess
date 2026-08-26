package com.kwazam.chess.view;

import com.kwazam.chess.controller.SquareClickListener;
import com.kwazam.chess.model.Board;
import com.kwazam.chess.model.GameModel;
import com.kwazam.chess.model.GameObserver;
import com.kwazam.chess.model.MoveRecord;
import com.kwazam.chess.model.Piece;
import com.kwazam.chess.model.PieceColor;
import com.kwazam.chess.model.Position;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.List;

/**
 * The board itself: a self-scaling, flippable render of the model. This
 * class only reads the model and reports raw clicks to its
 * {@link SquareClickListener} (the Controller) - it never mutates game
 * state directly, keeping it a pure View per the assignment's MVC
 * requirement.
 *
 * Two user-friendliness features live here: the board rescales to fill
 * whatever size the window is resized to (keeping square aspect ratio),
 * and it visually flips 180 degrees whenever it becomes RED's turn so each
 * player always sees their own side "nearest" them.
 *
 * Two input gestures are both supported, purely as View-layer mechanics -
 * neither introduces any new decision the Controller doesn't already make:
 * click-then-click (press a piece to select it, press a highlighted square
 * to move there - unchanged from before) and drag-and-drop (press a piece
 * and drag it to a highlighted square in one motion). A drag is really
 * just the same two clicks with the mouse button held down in between: the
 * press still goes through {@link SquareClickListener#onSquareClicked} to
 * select as normal, and a completed drop over a legal square replays that
 * same call with the destination - the Controller can't tell the
 * difference, and doesn't need to.
 */
public class BoardView extends JPanel implements GameObserver {

    private static final int DRAG_THRESHOLD_PX = 4;

    private final GameModel model;
    private SquareClickListener clickListener;

    private Position selected;
    private List<Position> highlightedMoves = Collections.emptyList();

    private boolean dragging;
    private boolean dragMoved;
    private Position dragOrigin;
    private Piece draggedPiece;
    private int pressX, pressY;
    private int dragX, dragY;

    public BoardView(GameModel model) {
        this.model = model;
        model.addObserver(this);
        setPreferredSize(new Dimension(500, 800));
        setBackground(ThemeManager.getInstance().background());
        ThemeManager.getInstance().addChangeListener(() -> {
            setBackground(ThemeManager.getInstance().background());
            repaint();
        });

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Position pos = screenPixelToBoardPosition(e.getX(), e.getY());
                if (pos == null) {
                    return;
                }
                if (clickListener != null) {
                    clickListener.onSquareClicked(pos);
                }
                // If that click just selected this exact square (i.e. it holds a piece
                // the current player may move), arm a potential drag from it.
                if (pos.equals(selected)) {
                    dragging = true;
                    dragMoved = false;
                    dragOrigin = pos;
                    draggedPiece = model.getBoard().getPieceAt(pos);
                    pressX = dragX = e.getX();
                    pressY = dragY = e.getY();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (!dragging) {
                    return;
                }
                dragX = e.getX();
                dragY = e.getY();
                if (!dragMoved && (Math.abs(dragX - pressX) > DRAG_THRESHOLD_PX || Math.abs(dragY - pressY) > DRAG_THRESHOLD_PX)) {
                    dragMoved = true;
                }
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!dragging) {
                    return;
                }
                dragging = false;
                Position releasePos = screenPixelToBoardPosition(e.getX(), e.getY());
                if (dragMoved && releasePos != null && !releasePos.equals(dragOrigin)
                        && highlightedMoves.contains(releasePos) && clickListener != null) {
                    clickListener.onSquareClicked(releasePos);
                }
                dragMoved = false;
                draggedPiece = null;
                repaint();
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    public void setSquareClickListener(SquareClickListener listener) {
        this.clickListener = listener;
    }

    public Position getSelectedPosition() {
        return selected;
    }

    public List<Position> getHighlightedMoves() {
        return highlightedMoves;
    }

    public void setSelection(Position pos, List<Position> legalMoves) {
        this.selected = pos;
        this.highlightedMoves = legalMoves;
        repaint();
    }

    public void clearSelection() {
        this.selected = null;
        this.highlightedMoves = Collections.emptyList();
        repaint();
    }

    private boolean isFlipped() {
        return model.getCurrentTurn() == PieceColor.RED;
    }

    /** Board -> screen square index, honoring the current flip. */
    private int screenRow(int boardRow) {
        return isFlipped() ? (Board.ROWS - 1 - boardRow) : boardRow;
    }

    private int screenCol(int boardCol) {
        return isFlipped() ? (Board.COLS - 1 - boardCol) : boardCol;
    }

    private int squareSize() {
        return Math.max(1, Math.min(getWidth() / Board.COLS, getHeight() / Board.ROWS));
    }

    private int boardPixelWidth() {
        return squareSize() * Board.COLS;
    }

    private int boardPixelHeight() {
        return squareSize() * Board.ROWS;
    }

    private int originX() {
        return (getWidth() - boardPixelWidth()) / 2;
    }

    private int originY() {
        return (getHeight() - boardPixelHeight()) / 2;
    }

    private Position screenPixelToBoardPosition(int px, int py) {
        int size = squareSize();
        int ox = originX();
        int oy = originY();
        int sc = (px - ox) / size;
        int sr = (py - oy) / size;
        if (sr < 0 || sr >= Board.ROWS || sc < 0 || sc >= Board.COLS) {
            return null;
        }
        int boardRow = isFlipped() ? (Board.ROWS - 1 - sr) : sr;
        int boardCol = isFlipped() ? (Board.COLS - 1 - sc) : sc;
        return new Position(boardRow, boardCol);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = squareSize();
        int ox = originX();
        int oy = originY();
        ThemeManager theme = ThemeManager.getInstance();

        MoveRecord lastMove = model.getMoveHistory().isEmpty() ? null
                : model.getMoveHistory().get(model.getMoveHistory().size() - 1);

        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                int sx = ox + screenCol(c) * size;
                int sy = oy + screenRow(r) * size;

                boolean isLight = (r + c) % 2 == 0;
                g2.setColor(isLight ? theme.lightSquare() : theme.darkSquare());
                g2.fillRect(sx, sy, size, size);

                Position pos = new Position(r, c);
                if (lastMove != null && (pos.equals(lastMove.getFrom()) || pos.equals(lastMove.getTo()))) {
                    g2.setColor(theme.lastMoveHighlight());
                    g2.fillRect(sx, sy, size, size);
                }
                if (selected != null && selected.equals(pos)) {
                    g2.setColor(theme.selectionHighlight());
                    g2.fillRect(sx, sy, size, size);
                }

                boolean isBeingDragged = dragging && dragMoved && pos.equals(dragOrigin);
                Piece piece = model.getBoard().getPieceAt(pos);
                if (piece != null && !isBeingDragged) {
                    drawPieceOnScreen(g2, piece, sx, sy, size);
                }

                if (highlightedMoves.contains(pos)) {
                    g2.setColor(theme.legalMoveHighlight());
                    int dot = size / 4;
                    g2.fillOval(sx + size / 2 - dot / 2, sy + size / 2 - dot / 2, dot, dot);
                }
            }
        }

        if (dragging && dragMoved && draggedPiece != null) {
            drawPieceOnScreen(g2, draggedPiece, dragX - size / 2, dragY - size / 2, size);
        }

        // Rank/file labels along the edges, flip-aware so they always read correctly for the current player.
        g2.setColor(theme.textColor());
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(9, size / 6)));
        for (int c = 0; c < Board.COLS; c++) {
            String label = String.valueOf((char) ('a' + c));
            int sx = ox + screenCol(c) * size;
            g2.drawString(label, sx + 4, oy + boardPixelHeight() + g2.getFontMetrics().getAscent());
        }
        for (int r = 0; r < Board.ROWS; r++) {
            String label = String.valueOf(Board.ROWS - r);
            int sy = oy + screenRow(r) * size;
            g2.drawString(label, ox - g2.getFontMetrics().stringWidth(label) - 4, sy + size / 2);
        }
    }

    /**
     * Draws one piece at the given screen square, rotating it 180 degrees
     * around its own center when the board is currently flipped. This is
     * the *only* place that rotation is applied, and it's applied
     * uniformly to every piece regardless of type - {@link PieceRenderer}
     * itself has no notion of the board flip at all (see its class
     * comment for the full split of responsibilities).
     */
    private void drawPieceOnScreen(Graphics2D g2, Piece piece, int sx, int sy, int size) {
        if (!isFlipped()) {
            PieceRenderer.draw(g2, piece, sx, sy, size);
            return;
        }
        Graphics2D rotated = (Graphics2D) g2.create();
        rotated.rotate(Math.PI, sx + size / 2.0, sy + size / 2.0);
        PieceRenderer.draw(rotated, piece, sx, sy, size);
        rotated.dispose();
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(Board.COLS * 30, Board.ROWS * 30);
    }

    @Override
    public void onGameStateChanged(GameModel model) {
        clearSelection();
        dragging = false;
        dragMoved = false;
        draggedPiece = null;
    }
}
