package com.kwazam.chess.model;

/**
 * Observer pattern: implemented by View components that need to repaint
 * whenever the model changes. This is what lets Board/GameModel stay
 * completely ignorant of Swing - they just call notifyObservers(), and
 * however many views are attached find out.
 */
public interface GameObserver {
    void onGameStateChanged(GameModel model);
}
