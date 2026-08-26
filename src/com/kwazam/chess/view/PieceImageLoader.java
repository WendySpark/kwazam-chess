package com.kwazam.chess.view;

import com.kwazam.chess.model.Piece;
import com.kwazam.chess.model.PieceColor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads the piece artwork from {@code assets/pieces/} (searched relative
 * to the working directory, matching the README's run instructions which
 * launch the app from the project root). If an image can't be found or
 * read, {@link #get} simply returns null and {@link PieceRenderer} falls
 * back to drawing its own vector glyph instead - a missing or relocated
 * assets folder degrades gracefully rather than crashing the game.
 */
final class PieceImageLoader {

    private static final String[] SEARCH_DIRS = { "assets/pieces", "Kwazam_Chess/assets/pieces", "../assets/pieces" };
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private PieceImageLoader() {
    }

    static BufferedImage get(Piece piece) {
        String key = piece.getColor() + "_" + piece.getTypeName();
        return CACHE.computeIfAbsent(key, k -> load(piece));
    }

    private static BufferedImage load(Piece piece) {
        String filename = displayName(piece.getColor()) + " " + piece.getTypeName() + ".png";

        for (String dir : SEARCH_DIRS) {
            File file = new File(dir, filename);
            if (file.isFile()) {
                try {
                    return ImageIO.read(file);
                } catch (IOException ignored) {
                    // try the next search location
                }
            }
        }

        try (InputStream in = PieceImageLoader.class.getResourceAsStream("/assets/pieces/" + filename)) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (IOException ignored) {
            // no bundled classpath resource either - caller falls back to a vector glyph
        }
        return null;
    }

    private static String displayName(PieceColor color) {
        String name = color.name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }
}
