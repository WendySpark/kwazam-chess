package com.kwazam.chess.view;

import com.kwazam.chess.model.Biz;
import com.kwazam.chess.model.Board;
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
 *   <li><b>Body orientation</b> ({@link #rotationTrigger}) - drawn rotated
 *   180 degrees from the shared artwork's raw orientation whenever exactly
 *   one of two things is true: the board is flipped, or this piece's own
 *   "default facing" trigger is set. For a Sau that trigger is simply its
 *   color (fixed: RED yes, BLUE no). For a Ram it is instead
 *   {@link Ram#effectiveDirection}, deliberately <em>not</em> the raw
 *   stored {@link Ram#getDirection()} field - a Ram sitting right at the
 *   far edge already knows its next move must bounce back (see
 *   {@code Ram.effectiveDirection}'s own doc), so its body (and arrow)
 *   must flip the instant it *arrives* at the edge, not one move later
 *   when the stored field finally catches up after the bounce is actually
 *   played.</li>
 *   <li><b>Ram's direction arrow</b> - a separate, always-accurate
 *   indicator of that same effective direction, computed independently of
 *   the body rotation above and drawn through an unrotated transform. It
 *   only cares about the real movement direction and the real screen
 *   flip, so it keeps pointing at the square the Ram will actually move
 *   to next no matter how its body happens to be drawn.</li>
 * </ul>
 */
public final class PieceRenderer {

    private PieceRenderer() {
    }

    public static void draw(Graphics2D g2, Piece piece, Board board, int x, int y, int size, boolean flipped) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        boolean bodyRotated = flipped != rotationTrigger(piece, board);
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
            drawRamArrow(g, (Ram) piece, board, x, y, size, flipped);
        }

        g.dispose();
    }

    /**
     * Whether this piece's body is drawn rotated 180 degrees from the raw
     * artwork by default (before the screen-flip rotation is even
     * considered - see {@link #draw}).
     * <p>
     * For a Sau this is a fixed per-color choice: RED always gets the
     * correction, BLUE never does.
     * <p>
     * For a Ram it deliberately is <em>not</em> fixed by color - it's
     * driven by which way the Ram is effectively heading right now
     * ({@link Ram#effectiveDirection}, which already accounts for it
     * sitting at the edge about to bounce). Since RED and BLUE start out
     * heading opposite ways, this happens to look color-coded at the start
     * of the game, but a Ram's body visibly changes the instant it reaches
     * the far edge, for either color - not one move later.
     */
    private static boolean rotationTrigger(Piece piece, Board board) {
        if (piece instanceof Ram) {
            return ((Ram) piece).effectiveDirection(board) == 1;
        }
        return piece instanceof Sau && piece.getColor() == PieceColor.RED;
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
     * square the Ram will actually move to next, given its real effective
     * direction (already accounting for sitting at the edge) and the real
     * screen flip.
     */
    private static void drawRamArrow(Graphics2D g, Ram ram, Board board, int x, int y, int size, boolean flipped) {
        Color color = pieceColor(ram).darker();
        int cx = x + size / 2;
        int cy = y + size / 2;
        int r = (int) (size * 0.36);

        boolean movesTowardHigherScreenRow = flipped != (ram.effectiveDirection(board) == 1);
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
