package view;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Runs the same action for every change to a text field. */
final class TextChangeListener implements DocumentListener {
    private final Runnable action;

    TextChangeListener(Runnable action) {
        this.action = action;
    }

    @Override
    public void insertUpdate(DocumentEvent event) {
        action.run();
    }

    @Override
    public void removeUpdate(DocumentEvent event) {
        action.run();
    }

    @Override
    public void changedUpdate(DocumentEvent event) {
        action.run();
    }
}
