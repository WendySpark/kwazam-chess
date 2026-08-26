package com.kwazam.chess.view;

import com.kwazam.chess.model.GameModel;
import com.kwazam.chess.model.GameObserver;
import com.kwazam.chess.model.MoveRecord;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;

/** Scrollable move log, always kept scrolled to the latest move. */
public class HistoryPanel extends JPanel implements GameObserver {

    private final GameModel model;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> list = new JList<>(listModel);

    public HistoryPanel(GameModel model) {
        this.model = model;
        model.addObserver(this);
        setLayout(new BorderLayout());
        setBorder(new TitledBorder("Move History"));
        setPreferredSize(new Dimension(220, 200));
        JScrollPane scroll = new JScrollPane(list);
        add(scroll, BorderLayout.CENTER);
        refresh();
    }

    private void refresh() {
        listModel.clear();
        for (MoveRecord m : model.getMoveHistory()) {
            listModel.addElement(m.toString());
        }
        if (!listModel.isEmpty()) {
            list.ensureIndexIsVisible(listModel.size() - 1);
        }
    }

    @Override
    public void onGameStateChanged(GameModel model) {
        refresh();
    }
}
