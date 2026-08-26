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
 * {@code flipped} tells this class whether the board is currently shown
 * rotated for RED's turn (see {@link BoardView}), and it affects the body
 * and a Ram's direction arrow in two deliberately *different* ways:
 * <ul>
 *   <li><b>Body orientation</b> - a decorative, per-color default. RED's
 *   Sau and RED's Ram are both drawn rotated 180 degrees from the shared
 *   artwork's default orientation when the board is unflipped (BLUE's
 *   turn), and back to the artwork's raw orientation once it's RED's turn
 *   and the board flips - the two rotations cancel out. This is a fixed
 *   per-color choice ({@link #needsLocalCorrection}), nothing to do with
 *   which way anything is actually moving.</li>
 *   <li><b>Ram's direction arrow</b> - a functional indicator of
 *   {@link Ram#getDirection()}, computed independently of the body's
 *   decorative rotation above. It only cares about the real movement
 *   direction and the real screen flip, so it keeps pointing at the
 *   square the Ram will actually move to next no matter how its body
 *   happens to be drawn.</li>
 * </ul>
 */
public final class PieceRenderer {

    private PieceRenderer() {
    }

    public static void draw(Graphics2D g2, Piece piece, int x, int y, int size, boolean flipped) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        boolean bodyRotated = flipped != needsLocalCorrection(piece);
        Graphics2D bodyG = g;
        if (bodyRotated) {
            bodyG = (Graphics2D) g.create();
            bodyG.rotate(Math.PI, x + size / 2.0, y + size / 2.0);
        }

        BufferedImage image = PieceImageLoader.get(piece);
        if (image != null) {
            drawImageBody(bodyG, image, x, y, size);
        } else {
            drawVectorBody(bodyG, piece, x, y, size);
        }
        if (bodyRotated) {
            bodyG.dispose();
        }

        if (piece instanceof Ram) {
            drawRamArrow(g, (Ram) piece, x, y, size, flipped);
        }

        g.dispose();
    }

    /** RED's Sau and RED's Ram both default to the opposite of the shared artwork's raw orientation. */
    private static boolean needsLocalCorrection(Piece piece) {
        return piece.getColor() == PieceColor.RED && (piece instanceof Sau || piece instanceof Ram);
    }

    private static void drawImageBody(Graphics2D g, BufferedImage image, int x, int y, int size) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int inset = (int) (size * 0.08);
        int drawSize = size - inset * 2;
        g.drawImage(image, x + inset, y + inset, drawSize, drawSize, null);
    }

    private static void drawVectorBody(Graphics2D g, Piece piece, int x, int y, int size) {
        Color fill = pieceColor(piece);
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
            drawRamBody(g, cx, cy, r, fill, outline);
        }
    }

    private static Color pieceColor(Piece piece) {
        return piece.getColor() == PieceColor.RED ? ThemeManager.getInstance().redPieceColor()
                : ThemeManager.getInstance().bluePieceColor();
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

    private static void drawRamBody(Graphics2D g, int cx, int cy, int r, Color fill, Color outline) {
        // An arch: a semicircle on a small rectangular base. Just the body -
        // the direction arrow is drawn separately by drawRamArrow.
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
    }

    /**
     * Drawn through the *un*rotated context (see {@link #draw}), independent
     * of the body's decorative local correction - this always points at the
     * square the Ram will actually move to next, given its real direction
     * and the real screen flip.
     */
    private static void drawRamArrow(Graphics2D g, Ram ram, int x, int y, int size, boolean flipped) {
        Color color = pieceColor(ram).darker();
        int cx = x + size / 2;
        int cy = y + size / 2;
        int r = (int) (size * 0.36);

        boolean movesTowardHigherScreenRow = flipped != (ram.getDirection() == 1);
        boolean pointsUp = !movesTowardHigherScreenRow;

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
