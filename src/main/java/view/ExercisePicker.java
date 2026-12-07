package view;

import entities.Exercise;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.util.UUID;
import java.util.function.Supplier;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/** Opens the exercise search for a single selection from a workout or template editor. */
final class ExercisePicker {
  private final Supplier<SearchExerciseView> createSearchView;

  ExercisePicker(Supplier<SearchExerciseView> createSearchView) {
    this.createSearchView = createSearchView;
  }

  Exercise choose(Component parent, String destination) {
    PickerDialog dialog = new PickerDialog(parent, createSearchView.get(), destination);
    dialog.setVisible(true);
    return dialog.selected;
  }

  private static final class PickerDialog extends JDialog {
    private Exercise selected;

    PickerDialog(Component parent, SearchExerciseView searchView, String destination) {
      super(SwingUtilities.getWindowAncestor(parent), "Add Exercise to " + destination,
          Dialog.ModalityType.APPLICATION_MODAL);
      setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
      searchView.setBackAction("Back to " + destination, this::dispose);
      searchView.setSelectionActions(this::confirmExercise, this::promptForCustomExercise);
      add(searchView);

      setPreferredSize(new Dimension(560, 530));
      pack();
      setLocationRelativeTo(parent);
    }

    private void promptForCustomExercise() {
      String name = JOptionPane.showInputDialog(this, "Enter a custom exercise name");
      while (name != null && name.isBlank()) {
        name = JOptionPane.showInputDialog(this, "Enter a name to add a custom exercise");
      }
      if (name != null) {
        confirmExercise(new Exercise.ExerciseBuilder()
            .id("custom-" + UUID.randomUUID())
            .name(name.strip())
            .build());
      }
    }

    private void confirmExercise(Exercise exercise) {
      selected = exercise;
      dispose();
    }
  }
}
