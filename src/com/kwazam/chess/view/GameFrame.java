package com.kwazam.chess.view;

import com.kwazam.chess.controller.GameController;
import com.kwazam.chess.model.GameModel;

import com.kwazam.chess.model.PieceColor;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * Top-level window. Wires the View components to a {@link GameController}
 * and exposes every action (new/save/load/undo/redo/theme/help) through a
 * menu bar that stays live throughout play - it never gets disabled
 * mid-game.
 */
public class GameFrame extends JFrame {

    public GameFrame(GameModel model) {
        super("Kwazam Chess");

        BoardView boardView = new BoardView(model);
        StatusPanel statusPanel = new StatusPanel(model);
        HistoryPanel historyPanel = new HistoryPanel(model);
        CapturedPanel capturedPanel = new CapturedPanel(model);

        GameController controller = new GameController(model, boardView, this);
        boardView.setSquareClickListener(controller);

        JPanel sidePanel = new JPanel(new BorderLayout(4, 4));
        sidePanel.add(statusPanel, BorderLayout.NORTH);
        sidePanel.add(historyPanel, BorderLayout.CENTER);
        sidePanel.add(capturedPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, boardView, sidePanel);
        splitPane.setResizeWeight(0.75);
        splitPane.setContinuousLayout(true);

        setLayout(new BorderLayout());
        add(splitPane, BorderLayout.CENTER);

        setJMenuBar(buildMenuBar(controller, boardView, sidePanel));

        setMinimumSize(new Dimension(600, 500));
        setPreferredSize(new Dimension(950, 800));
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private JMenuBar buildMenuBar(GameController controller, BoardView boardView, JPanel sidePanel) {
        JMenuBar menuBar = new JMenuBar();

        JMenu gameMenu = new JMenu("Game");
        gameMenu.add(menuItem("New Game", KeyEvent.VK_N, e -> controller.newGame()));
        gameMenu.add(menuItem("Save Game...", KeyEvent.VK_S, e -> controller.saveGame()));
        gameMenu.add(menuItem("Load Game...", KeyEvent.VK_L, e -> controller.loadGame()));
        gameMenu.addSeparator();
        gameMenu.add(menuItem("Exit", KeyEvent.VK_Q, e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Exit Kwazam Chess?", "Exit",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        }));

        JMenu editMenu = new JMenu("Edit");
        editMenu.add(menuItem("Undo", KeyEvent.VK_Z, e -> controller.undo()));
        editMenu.add(menuItem("Redo", KeyEvent.VK_Y, e -> controller.redo()));

        JMenu computerMenu = new JMenu("Computer");
        ButtonGroup opponentGroup = new ButtonGroup();
        JRadioButtonMenuItem noComputer = new JRadioButtonMenuItem("Disabled (two human players)", true);
        JRadioButtonMenuItem computerPlaysRed = new JRadioButtonMenuItem("Computer plays RED");
        JRadioButtonMenuItem computerPlaysBlue = new JRadioButtonMenuItem("Computer plays BLUE");
        noComputer.addActionListener(e -> controller.setComputerOpponent(null));
        computerPlaysRed.addActionListener(e -> controller.setComputerOpponent(PieceColor.RED));
        computerPlaysBlue.addActionListener(e -> controller.setComputerOpponent(PieceColor.BLUE));
        opponentGroup.add(noComputer);
        opponentGroup.add(computerPlaysRed);
        opponentGroup.add(computerPlaysBlue);
        computerMenu.add(noComputer);
        computerMenu.add(computerPlaysRed);
        computerMenu.add(computerPlaysBlue);
        computerMenu.addSeparator();

        ButtonGroup difficultyGroup = new ButtonGroup();
        JRadioButtonMenuItem easy = new JRadioButtonMenuItem("Difficulty: Easy");
        JRadioButtonMenuItem medium = new JRadioButtonMenuItem("Difficulty: Medium", true);
        JRadioButtonMenuItem hard = new JRadioButtonMenuItem("Difficulty: Hard");
        easy.addActionListener(e -> controller.setDifficulty(1));
        medium.addActionListener(e -> controller.setDifficulty(3));
        hard.addActionListener(e -> controller.setDifficulty(5));
        difficultyGroup.add(easy);
        difficultyGroup.add(medium);
        difficultyGroup.add(hard);
        computerMenu.add(easy);
        computerMenu.add(medium);
        computerMenu.add(hard);

        JMenu viewMenu = new JMenu("View");
        JCheckBoxMenuItem themeItem = new JCheckBoxMenuItem("Dark Theme");
        themeItem.addActionListener(e -> {
            ThemeManager.getInstance().toggle();
            boardView.repaint();
            sidePanel.repaint();
            repaint();
        });
        viewMenu.add(themeItem);

        JCheckBoxMenuItem soundItem = new JCheckBoxMenuItem("Sound Effects", true);
        soundItem.addActionListener(e -> SoundPlayer.getInstance().setMuted(!soundItem.isSelected()));
        viewMenu.add(soundItem);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.add(menuItem("How to Play", KeyEvent.VK_H, e -> showRulesDialog()));
        helpMenu.add(menuItem("About", 0, e -> JOptionPane.showMessageDialog(this,
                "Kwazam Chess\nCCP6224 Object Oriented Analysis and Design",
                "About", JOptionPane.INFORMATION_MESSAGE)));

        menuBar.add(gameMenu);
        menuBar.add(editMenu);
        menuBar.add(computerMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private JMenuItem menuItem(String label, int accelKey, java.util.function.Consumer<ActionEvent> action) {
        JMenuItem item = new JMenuItem(label);
        if (accelKey != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(accelKey, java.awt.event.InputEvent.CTRL_DOWN_MASK));
        }
        item.addActionListener(action::accept);
        return item;
    }

    private void showRulesDialog() {
        String rules =
                "KWAZAM CHESS - HOW TO PLAY\n\n"
                + "Board: 5 columns x 8 rows. BLUE moves first.\n\n"
                + "Ram   - moves 1 step forward; bounces back at the far edge.\n"
                + "Biz   - moves in an L-shape (3x2); the only piece that can jump over others.\n"
                + "Tor   - slides any distance orthogonally (like a rook).\n"
                + "Xor   - slides any distance diagonally (like a bishop).\n"
                + "Sau   - moves 1 step in any direction; capture it to win.\n\n"
                + "Every 2 full turns, ALL Tor pieces become Xor and ALL Xor pieces\n"
                + "become Tor, simultaneously - this is the mechanic that makes\n"
                + "Kwazam Chess unlike standard chess.\n\n"
                + "Click a piece to see its legal moves highlighted, then click a\n"
                + "highlighted square to move there. The board flips each turn so\n"
                + "whoever is moving always sees their own side nearest them.\n\n"
                + "Optionally, use the Computer menu to let the AI play one side.";
        JTextArea area = new JTextArea(rules);
        area.setEditable(false);
        area.setLineWrap(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "How to Play",
                JOptionPane.PLAIN_MESSAGE);
    }
}
