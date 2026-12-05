package view;

import entities.Exercise;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;

/** Lets the editor choose a catalog exercise or enter a custom exercise name. */
final class ExercisePicker {
    private final Supplier<List<Exercise>> loadCatalog;
    private final JPanel form = new JPanel(new BorderLayout(0, 6));
    private final JTextField name = new JTextField(25);
    private final WrappingText status = new WrappingText("");
    private final DefaultListModel<Exercise> matches = new DefaultListModel<>();
    private final JList<Exercise> results = new JList<>(matches);

    private List<Exercise> catalog = List.of();
    private boolean loading;
    private boolean loaded;

    ExercisePicker(Supplier<List<Exercise>> loadCatalog) {
        this.loadCatalog = loadCatalog;
        JPanel search = new JPanel(new BorderLayout(0, 4));
        JLabel label = new JLabel("Search or enter a custom exercise name");
        label.setLabelFor(name);
        search.add(label, BorderLayout.NORTH);
        search.add(name, BorderLayout.CENTER);
        form.add(search, BorderLayout.NORTH);
        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        WrappingText renderer = new WrappingText("");
        renderer.setOpaque(true);
        results.setCellRenderer((list, exercise, index, selected, focused) -> {
            renderer.setText(exercise.getName());
            renderer.setForeground(selected ? list.getSelectionForeground() : list.getForeground());
            renderer.setBackground(selected ? list.getSelectionBackground() : list.getBackground());
            // The dialog is packed before the list receives its viewport width.
            int width = list.getWidth() > 0 ? list.getWidth() : 340;
            renderer.setSize(width, 1);
            return renderer;
        });
        JScrollPane scroll = new JScrollPane(results,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(370, 170));
        form.add(scroll, BorderLayout.CENTER);
        form.add(status, BorderLayout.SOUTH);
        name.getDocument().addDocumentListener(new TextChangeListener(this::filterCatalog));
    }

    Exercise choose(Component parent) {
        name.setText("");
        filterCatalog();
        if (!loaded && !loading) {
            fetchCatalog();
        }

        Object[] options = {"Add Exercise", "Cancel"};
        while (JOptionPane.showOptionDialog(parent, form, "Add Exercise", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]) == JOptionPane.OK_OPTION) {
            Exercise selected = results.getSelectedValue();
            if (selected != null) {
                return selected;
            }
            Exercise custom = createCustomExercise(name.getText());
            if (custom != null) {
                return custom;
            }
            status.setText("Select an exercise or enter a name.");
        }
        return null;
    }

    static Exercise createCustomExercise(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        return new Exercise.ExerciseBuilder()
                .id("custom-" + UUID.randomUUID())
                .name(name.strip())
                .build();
    }

    private void filterCatalog() {
        String query = name.getText().strip().toLowerCase(Locale.ROOT);
        matches.clear();
        for (Exercise exercise : catalog) {
            if (exercise.getName().toLowerCase(Locale.ROOT).contains(query)) {
                matches.addElement(exercise);
            }
        }
        if (loaded) {
            status.setText(matches.isEmpty() ? "No catalog matches." : "Select a match to use it.");
        }
    }

    private void fetchCatalog() {
        loading = true;
        status.setText("Loading ExerciseDB...");
        new SwingWorker<List<Exercise>, Void>() {
            @Override
            protected List<Exercise> doInBackground() {
                return loadCatalog.get();
            }

            @Override
            protected void done() {
                loading = false;
                try {
                    catalog = get();
                    loaded = true;
                    filterCatalog();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Catalog loading was interrupted.");
                } catch (ExecutionException e) {
                    status.setText("ExerciseDB is unavailable. You can enter a name.");
                }
            }
        }.execute();
    }
}
