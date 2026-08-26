package com.kwazam.chess.view;

import com.kwazam.chess.model.Biz;
import com.kwazam.chess.model.Piece;
import com.kwazam.chess.model.PieceColor;
import com.kwazam.chess.model.Ram;
import com.kwazam.chess.model.Sau;
import com.kwazam.chess.model.Tor;
import com.kwazam.chess.model.Xor;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * Draws each piece as a distinct vector glyph (no bundled image assets) so
 * the project is self-contained. A Ram is drawn with a small arrow showing
 * its *current* bounce direction - a direct, at-a-glance reflection of the
 * live {@code Ram.direction} model state, which is otherwise invisible.
 */
public final class PieceRenderer {

    private PieceRenderer() {
    }

    /**
     * @param screenUp true if, given the current board flip, this piece's
     *                 "toward higher row index" direction currently points
     *                 toward the top of the screen.
     */
    public static void draw(Graphics2D g2, Piece piece, int x, int y, int size, boolean screenUp) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill = piece.getColor() == PieceColor.RED ? ThemeManager.getInstance().redPieceColor()
                : ThemeManager.getInstance().bluePieceColor();
        Color outline = fill.darker();

        int cx = x + size / 2;
        int cy = y + size / 2;
        int r = (int) (size * 0.36);

        g.setStroke(new BasicStroke(Math.max(1.5f, size * 0.045f)));

        if (piece instanceof Tor) {
            drawCircle(g, cx, cy, r, fill, outline);
            drawPlus(g, cx, cy, r, outline);
        } else if (piece instanceof Xor) {
            drawCircle(g, cx, cy, r, fill, outline);
            drawCross(g, cx, cy, r, outline);
        } else if (piece instanceof Biz) {
            drawBiz(g, cx, cy, r, fill, outline);
        } else if (piece instanceof Sau) {
            drawSau(g, cx, cy, r, piece.getColor(), fill, outline);
        } else if (piece instanceof Ram) {
            drawRam(g, cx, cy, r, fill, outline, screenUp);
        }

        g.dispose();
    }

    private static void drawCircle(Graphics2D g, int cx, int cy, int r, Color fill, Color outline) {
        Ellipse2D circle = new Ellipse2D.Double(cx - r, cy - r, r * 2.0, r * 2.0);
        g.setColor(fill);
        g.fill(circle);
        g.setColor(outline);
        g.draw(circle);
    }

    private static void drawPlus(Graphics2D g, int cx, int cy, int r, Color color) {
        g.setColor(color);
        int arm = (int) (r * 0.6);
        g.drawLine(cx - arm, cy, cx + arm, cy);
        g.drawLine(cx, cy - arm, cx, cy + arm);
    }

    private static void drawCross(Graphics2D g, int cx, int cy, int r, Color color) {
        g.setColor(color);
        int arm = (int) (r * 0.55);
        g.drawLine(cx - arm, cy - arm, cx + arm, cy + arm);
        g.drawLine(cx - arm, cy + arm, cx + arm, cy - arm);
    }

    private static void drawBiz(Graphics2D g, int cx, int cy, int r, Color fill, Color outline) {
        // Diamond with a horizontal bar - a distinct, non-circular silhouette.
        Path2D diamond = new Path2D.Double();
        diamond.moveTo(cx, cy - r);
        diamond.lineTo(cx + r, cy);
        diamond.lineTo(cx, cy + r);
        diamond.lineTo(cx - r, cy);
        diamond.closePath();
        g.setColor(fill);
        g.fill(diamond);
        g.setColor(outline);
        g.draw(diamond);
        g.drawLine(cx - (int) (r * 0.55), cy, cx + (int) (r * 0.55), cy);
    }

    private static void drawSau(Graphics2D g, int cx, int cy, int r, PieceColor color, Color fill, Color outline) {
        // RED's Sau points toward BLUE (down); BLUE's points toward RED (up) - matches the reference layout.
        boolean pointsDown = color == PieceColor.RED;
        Path2D triangle = new Path2D.Double();
        if (pointsDown) {
            triangle.moveTo(cx - r, cy - r * 0.7);
            triangle.lineTo(cx + r, cy - r * 0.7);
            triangle.lineTo(cx, cy + r);
        } else {
            triangle.moveTo(cx - r, cy + r * 0.7);
            triangle.lineTo(cx + r, cy + r * 0.7);
            triangle.lineTo(cx, cy - r);
        }
        triangle.closePath();
        g.setColor(fill);
        g.fill(triangle);
        g.setColor(outline);
        g.draw(triangle);
    }

    private static void drawRam(Graphics2D g, int cx, int cy, int r, Color fill, Color outline, boolean screenUp) {
        // An arch: a semicircle on a small rectangular base.
        int baseHeight = (int) (r * 0.55);
        Path2D arch = new Path2D.Double();
        arch.moveTo(cx - r, cy + r);
        arch.lineTo(cx - r, cy + r - baseHeight);
        arch.append(new java.awt.geom.Arc2D.Double(cx - r, cy + r - baseHeight - r, r * 2.0, r * 2.0, 0, 180, java.awt.geom.Arc2D.OPEN), true);
        arch.lineTo(cx + r, cy + r);
        arch.closePath();
        g.setColor(fill);
        g.fill(arch);
        g.setColor(outline);
        g.draw(arch);

        // Direction arrow: points toward the top of the screen if this Ram's
        // next move goes toward the top given the current flip, else bottom.
        int arrowY = screenUp ? cy - r - 4 : cy + r + 4;
        int tipY = screenUp ? arrowY - 8 : arrowY + 8;
        Path2D arrow = new Path2D.Double();
        arrow.moveTo(cx - 6, arrowY);
        arrow.lineTo(cx + 6, arrowY);
        arrow.lineTo(cx, tipY);
        arrow.closePath();
        g.setColor(outline);
        g.fill(arrow);
    }
}
