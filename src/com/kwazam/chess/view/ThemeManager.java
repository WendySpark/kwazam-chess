package com.kwazam.chess.view;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton pattern: a single, globally-shared source of truth for the
 * current color theme (light/dark) so every view component paints in sync
 * without each of them needing a reference wired through by hand. Purely a
 * View-layer concern - the model has no idea this class exists.
 */
public final class ThemeManager {

    private static final ThemeManager INSTANCE = new ThemeManager();

    private boolean dark = false;
    private final List<Runnable> listeners = new ArrayList<>();

    private ThemeManager() {
    }

    public static ThemeManager getInstance() {
        return INSTANCE;
    }

    public void addChangeListener(Runnable listener) {
        listeners.add(listener);
    }

    public void toggle() {
        dark = !dark;
        for (Runnable r : listeners) {
            r.run();
        }
    }

    public boolean isDark() {
        return dark;
    }

    public Color background() {
        return dark ? new Color(30, 30, 34) : new Color(240, 240, 242);
    }

    public Color panelBackground() {
        return dark ? new Color(45, 45, 50) : Color.WHITE;
    }

    public Color textColor() {
        return dark ? new Color(230, 230, 230) : new Color(20, 20, 20);
    }

    public Color lightSquare() {
        return dark ? new Color(70, 70, 78) : new Color(235, 220, 190);
    }

    public Color darkSquare() {
        return dark ? new Color(45, 45, 52) : new Color(150, 110, 75);
    }

    public Color selectionHighlight() {
        return new Color(255, 215, 0, 160);
    }

    public Color legalMoveHighlight() {
        return new Color(40, 180, 60, 150);
    }

    public Color lastMoveHighlight() {
        return dark ? new Color(90, 130, 200, 90) : new Color(120, 160, 255, 100);
    }

    public Color redPieceColor() {
        return new Color(196, 40, 40);
    }

    public Color bluePieceColor() {
        return new Color(35, 90, 196);
    }
}
