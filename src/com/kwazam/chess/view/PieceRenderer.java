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
import java.awt.image.BufferedImage;

/**
 * Draws a single piece at its own local origin, preferring the artwork in
 * {@code assets/pieces/} (via {@link PieceImageLoader}) and falling back
 * to a hand-drawn vector glyph if that artwork can't be found - so the
 * game never breaks if the assets folder is missing or moved, it just
 * looks plainer.
 *
 * Two independent things can rotate a piece 180 degrees, and callers
 * should not confuse them:
 * <ul>
 *   <li><b>Local correction</b> (handled entirely inside this class): the
 *   Sau artwork is provided in a single orientation for both colors, but
 *   the reference layout has RED's Sau facing the opposite way from
 *   BLUE's. {@link #draw} applies that fixed per-color correction itself.
 *   A Ram's small direction-arrow overlay is also purely local - it just
 *   reads {@link Ram#getDirection()} and points up or down accordingly,
 *   with no awareness of the screen at all.</li>
 *   <li><b>Screen-flip rotation</b> (the caller's job, see {@link BoardView}):
 *   when the board is visually flipped for RED's turn, every piece's
 *   entire rendering - body and any overlay - needs to be rotated 180
 *   degrees again around its own square to stay right-side-up from the
 *   current player's perspective. This class has no notion of board flip
 *   at all; {@code BoardView} wraps each call to {@link #draw} in that
 *   rotation itself.</li>
 * </ul>
 */
public final class PieceRenderer {

    private PieceRenderer() {
    }

    public static void draw(Graphics2D g2, Piece piece, int x, int y, int size) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (needsLocalCorrection(piece)) {
            g.rotate(Math.PI, x + size / 2.0, y + size / 2.0);
        }

        BufferedImage image = PieceImageLoader.get(piece);
        if (image != null) {
            drawImage(g, image, piece, x, y, size);
        } else {
            drawVector(g, piece, x, y, size);
        }

        g.dispose();
    }

    /** RED's Sau faces opposite to how the shared artwork/vector glyph is drawn by default. */
    private static boolean needsLocalCorrection(Piece piece) {
        return piece instanceof Sau && piece.getColor() == PieceColor.RED;
    }

    private static void drawImage(Graphics2D g, BufferedImage image, Piece piece, int x, int y, int size) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int inset = (int) (size * 0.08);
        int drawSize = size - inset * 2;
        g.drawImage(image, x + inset, y + inset, drawSize, drawSize, null);

        if (piece instanceof Ram) {
            Color fill = piece.getColor() == PieceColor.RED ? ThemeManager.getInstance().redPieceColor()
                    : ThemeManager.getInstance().bluePieceColor();
            int cx = x + size / 2;
            int cy = y + size / 2;
            int r = (int) (size * 0.36);
            boolean pointsUp = ((Ram) piece).getDirection() == -1;
            drawDirectionArrow(g, cx, cy, r, fill.darker(), pointsUp);
        }
    }

    private static void drawVector(Graphics2D g, Piece piece, int x, int y, int size) {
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
            drawSau(g, cx, cy, r, fill, outline);
        } else if (piece instanceof Ram) {
            boolean pointsUp = ((Ram) piece).getDirection() == -1;
            drawRam(g, cx, cy, r, fill, outline, pointsUp);
        }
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

    private static void drawSau(Graphics2D g, int cx, int cy, int r, Color fill, Color outline) {
        // Canonical orientation only: points up, matching BLUE's facing and the
        // artwork's default. RED gets flipped by draw()'s local correction.
        Path2D triangle = new Path2D.Double();
        triangle.moveTo(cx - r, cy + r * 0.7);
        triangle.lineTo(cx + r, cy + r * 0.7);
        triangle.lineTo(cx, cy - r);
        triangle.closePath();
        g.setColor(fill);
        g.fill(triangle);
        g.setColor(outline);
        g.draw(triangle);
    }

    private static void drawRam(Graphics2D g, int cx, int cy, int r, Color fill, Color outline, boolean pointsUp) {
        // An arch: a semicircle on a small rectangular base. The body stays
        // upright regardless of direction - only the small arrow below moves.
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

        drawDirectionArrow(g, cx, cy, r, outline, pointsUp);
    }

    /** Small arrow overlay showing a Ram's current bounce direction, purely in local (pre-screen-flip) terms. */
    private static void drawDirectionArrow(Graphics2D g, int cx, int cy, int r, Color color, boolean pointsUp) {
        int arrowY = pointsUp ? cy - r - 4 : cy + r + 4;
        int tipY = pointsUp ? arrowY - 8 : arrowY + 8;
        Path2D arrow = new Path2D.Double();
        arrow.moveTo(cx - 6, arrowY);
        arrow.lineTo(cx + 6, arrowY);
        arrow.lineTo(cx, tipY);
        arrow.closePath();
        g.setColor(color);
        g.fill(arrow);
    }
}
