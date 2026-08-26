package com.kwazam.chess.view;

import com.kwazam.chess.model.GameModel;
import com.kwazam.chess.model.GameObserver;
import com.kwazam.chess.model.GameStatus;
import com.kwazam.chess.model.PieceColor;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;

/**
 * Shows whose turn it is, the game result once decided, and a live
 * countdown to the next global Tor/Xor transformation - making the game's
 * signature rule transparent instead of a surprise.
 */
public class StatusPanel extends JPanel implements GameObserver {

    private final GameModel model;
    private final JLabel turnLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel transformLabel = new JLabel("", SwingConstants.CENTER);

    public StatusPanel(GameModel model) {
        this.model = model;
        model.addObserver(this);
        setLayout(new BorderLayout());
        turnLabel.setFont(turnLabel.getFont().deriveFont(Font.BOLD, 16f));
        add(turnLabel, BorderLayout.NORTH);
        add(transformLabel, BorderLayout.SOUTH);
        refresh();
    }

    private void refresh() {
        if (model.getStatus() == GameStatus.IN_PROGRESS) {
            turnLabel.setText((model.getCurrentTurn() == PieceColor.RED ? "RED" : "BLUE") + " to move");
        } else {
            turnLabel.setText((model.getStatus() == GameStatus.RED_WINS ? "RED" : "BLUE") + " WINS!");
        }
        int turnsLeft = model.getTurnsUntilTransform();
        transformLabel.setText("Next Tor/Xor swap in " + turnsLeft + " turn" + (turnsLeft == 1 ? "" : "s"));
    }

    @Override
    public void onGameStateChanged(GameModel model) {
        refresh();
    }
}
