package com.kwazam.chess.model;

/** Overall state of a game, driven purely by capture of a Sau piece. */
public enum GameStatus {
    IN_PROGRESS,
    RED_WINS,
    BLUE_WINS
}
