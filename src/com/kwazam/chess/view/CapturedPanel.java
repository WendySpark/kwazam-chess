package com.kwazam.chess.view;

import com.kwazam.chess.model.Board;
import com.kwazam.chess.model.GameModel;
import com.kwazam.chess.model.GameObserver;
import com.kwazam.chess.model.MoveRecord;
import com.kwazam.chess.model.PieceColor;
import com.kwazam.chess.model.PieceFactory;
import com.kwazam.chess.model.Position;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Shows each side's captured-pieces tray. Deliberately holds no state of
 * its own: on every model change it simply re-derives both trays from
 * {@link GameModel#getMoveHistory()}, so it can never drift out of sync
 * with the model (including after an undo, which truncates the history).
 */
public class CapturedPanel extends JPanel implements GameObserver {

    private final GameModel model;
    // Only used to satisfy PieceRenderer's Board parameter for these decorative,
    // off-board tray icons - never part of an actual game.
    private final Board dummyBoard = new Board();

    public CapturedPanel(GameModel model) {
        this.model = model;
        model.addObserver(this);
        setLayout(new GridLayout(2, 1, 0, 4));
        setBackground(ThemeManager.getInstance().panelBackground());
        setPreferredSize(new Dimension(200, 70));
    }

    private List<Character> capturedSymbolsFor(PieceColor victimColor) {
        List<Character> symbols = new ArrayList<>();
        for (MoveRecord m : model.getMoveHistory()) {
            if (m.hasCapture() && m.getCapturedColor() == victimColor) {
                symbols.add(m.getCapturedType().charAt(0));
            }
        }
        return symbols;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ThemeManager.getInstance().panelBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        int rowHeight = getHeight() / 2;
        int iconSize = Math.min(rowHeight - 6, 26);

        drawTray(g2, capturedSymbolsFor(PieceColor.BLUE), PieceColor.RED, 4, 2, iconSize);
        drawTray(g2, capturedSymbolsFor(PieceColor.RED), PieceColor.BLUE, 4, rowHeight + 2, iconSize);
    }

    private void drawTray(Graphics2D g2, List<Character> symbols, PieceColor capturingColor, int x, int y, int iconSize) {
        int cx = x;
        for (char symbol : symbols) {
            // Row 3 (not an edge row) so a captured Ram's icon never looks like it's mid-bounce.
            com.kwazam.chess.model.Piece dummy = PieceFactory.createPiece(symbol, capturingColor.opposite(), new Position(3, 0));
            PieceRenderer.draw(g2, dummy, dummyBoard, cx, y, iconSize, false);
            cx += iconSize + 2;
        }
    }

    @Override
    public void onGameStateChanged(GameModel model) {
        repaint();
    }
}
