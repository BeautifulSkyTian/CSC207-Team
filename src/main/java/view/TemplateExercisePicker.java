package view;

import entities.Exercise;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.util.function.Supplier;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/** Opens the exercise search for a single selection from the template editor. */
final class TemplateExercisePicker {
  private final Supplier<SearchExerciseView> createSearchView;

  TemplateExercisePicker(Supplier<SearchExerciseView> createSearchView) {
    this.createSearchView = createSearchView;
  }

  Exercise choose(Component parent) {
    PickerDialog dialog = new PickerDialog(parent, createSearchView.get());
    dialog.setVisible(true);
    return dialog.selected;
  }

  private static final class PickerDialog extends JDialog {
    private Exercise selected;

    PickerDialog(Component parent, SearchExerciseView searchView) {
      super(SwingUtilities.getWindowAncestor(parent), "Add Exercise to Template",
          Dialog.ModalityType.APPLICATION_MODAL);
      setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
      searchView.setBackAction("Back to Template", this::dispose);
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
        confirmExercise(ExercisePicker.createCustomExercise(name));
      }
    }

    private void confirmExercise(Exercise exercise) {
      selected = exercise;
      dispose();
    }
  }
}
