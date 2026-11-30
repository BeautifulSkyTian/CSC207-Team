package view;

import interface_adapter.view_history.HistoryViewModel;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Displays saved workouts and provides a way back to the template list. */
public final class HistoryView extends JPanel {
    public HistoryView(HistoryViewModel model, Runnable back) {
        super(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel title = new JLabel("Workout History");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        JTextArea entries = new JTextArea(model.getState(), 16, 30);
        entries.setEditable(false);
        entries.setLineWrap(true);
        entries.setWrapStyleWord(true);
        add(new JScrollPane(entries), BorderLayout.CENTER);
        model.addPropertyChangeListener(event -> {
            entries.setText(model.getState());
            entries.setCaretPosition(0);
        });

        JButton button = new JButton("Back to Templates");
        button.addActionListener(event -> back.run());
        add(button, BorderLayout.SOUTH);
    }
}
