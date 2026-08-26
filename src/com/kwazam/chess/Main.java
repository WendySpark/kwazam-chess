package com.kwazam.chess;

import com.kwazam.chess.model.GameModel;
import com.kwazam.chess.view.GameFrame;

import javax.swing.SwingUtilities;

/** Application entry point. Builds the Model, then the View/Controller on the Swing event thread. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameModel model = new GameModel();
            GameFrame frame = new GameFrame(model);
            frame.setVisible(true);
        });
    }
}
