package com.kwazam.chess.controller;

import com.kwazam.chess.model.Position;

/**
 * Callback the View uses to hand a raw board-square click to the
 * Controller. The View only ever reports "this square was clicked" - it
 * has no opinion on what that means; deciding what happens next is the
 * Controller's job.
 */
public interface SquareClickListener {
    void onSquareClicked(Position position);
}
