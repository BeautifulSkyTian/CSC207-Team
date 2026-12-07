package view;

import data_access.InMemoryActiveWorkoutStore;
import entities.Exercise;
import entities.ExerciseSetGroup;
import entities.MeasurementType;
import entities.OngoingWorkout;
import entities.Template;
import interface_adapter.edit_workout.EditWorkoutController;
import interface_adapter.edit_workout.EditWorkoutPresenter;
import interface_adapter.workout.WorkoutState;
import interface_adapter.workout.WorkoutViewModel;
import org.junit.jupiter.api.Test;
import use_case.edit_workout.EditWorkoutInteractor;
import use_case.workout.WorkoutSnapshot;

import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.*;

class EditWorkoutFlowTest {
    @Test
    void measurementsAndCheckboxesUpdateWhileTyping() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ExerciseSetGroup group = new ExerciseSetGroup(exercise("squat"));
            group.addWeightRepSet(30, 8);
            Template template = new Template("Strength");
            template.addGroup(group);
            OngoingWorkout workout = new OngoingWorkout("session", template);
            WorkoutViewModel model = new WorkoutViewModel();
            model.setState(WorkoutState.from(WorkoutSnapshot.from(workout)));
            WorkoutView view = new WorkoutView(model, controller(workout, model), () -> fail("Search was not requested"));

            find(view, JCheckBox.class).get(0).doClick(0);
            assertTrue(workout.isCompleted(0, 0));
            JCheckBox checked = find(view, JCheckBox.class).get(0);
            assertFalse(checked.isContentAreaFilled());
            BufferedImage icon = new BufferedImage(25, 25, BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics graphics = icon.getGraphics();
            try {
                checked.getSelectedIcon().paintIcon(checked, graphics, 0, 0);
            } finally {
                graphics.dispose();
            }
            assertEquals(0xff414141, icon.getRGB(12, 2));
            find(view, JTextField.class).get(1).setText("bad");
            assertFalse(workout.isCompleted(0, 0));
            assertNull(workout.getGroup(0).getSet(0).getReps());
            assertEquals("bad", find(view, JTextField.class).get(1).getText());
            assertTrue(model.getError().contains("Reps"));
            assertNotNull(find(view, JCheckBox.class).get(0).getToolTipText());
            assertTrue(find(view, JButton.class).stream().noneMatch(button -> "Apply".equals(button.getText())));

            click(view, "Add Set");
            assertEquals(2, find(view, JCheckBox.class).size());
            assertEquals("bad", find(view, JTextField.class).get(1).getText());
            assertFalse(workout.getGroup(0).getSet(1).canComplete());
            find(view, JCheckBox.class).get(1).doClick(0);
            assertFalse(workout.isCompleted(0, 1));
            assertFalse(find(view, JCheckBox.class).get(1).isSelected());
            assertTrue(find(view, WrappingText.class).stream()
                    .filter(label -> "Workout editor status".equals(
                            label.getAccessibleContext().getAccessibleName()))
                    .anyMatch(label -> label.getText().contains("Fill in both")));

            find(view, JTextField.class).get(0).setText("25");
            find(view, JTextField.class).get(1).setText("10");
            assertNull(find(view, JCheckBox.class).get(0).getToolTipText());
            find(view, JCheckBox.class).get(0).doClick(0);
            assertEquals(List.of(25.0), workout.getCompletedExercises().get(0).getWeights());
            assertEquals(List.of(10), workout.getCompletedExercises().get(0).getReps());
            assertEquals(30.0, group.getWeight(0));
            assertEquals(8, group.getReps(0));
        });
    }

    @Test
    void addedTimeDistanceExerciseUsesSecondsAndRejectsStaleRequests() {
        OngoingWorkout workout = new OngoingWorkout("session", new Template("Mixed"));
        WorkoutViewModel model = new WorkoutViewModel();
        EditWorkoutController controller = controller(workout, model);

        controller.addExercise("session", exercise("run"), MeasurementType.TIME_DISTANCE);
        assertEquals(1, workout.getGroupCount());
        assertEquals(1, workout.getGroup(0).getSetCount());
        assertEquals("Time (s)", model.getState().getGroups().get(0).getFirstLabel());
        controller.setCompleted("session", 0, 0, true);
        assertNotNull(model.getError());
        assertFalse(workout.isCompleted(0, 0));

        controller.editSet("session", 0, 0, "1:30", "0.5");
        assertTrue(model.getError().contains("whole seconds"));
        controller.editSet("session", 0, 0, "90", "0.5");
        controller.setCompleted("session", 0, 0, true);
        assertEquals(List.of(90), workout.getCompletedExercises().get(0).getTimes());
        assertEquals(List.of(0.5), workout.getCompletedExercises().get(0).getDistances());

        controller.addSet("stale", 0);
        assertEquals(1, workout.getGroup(0).getSetCount());
        assertNotNull(model.getError());
        workout.markFinished();
        assertThrows(IllegalStateException.class, () -> workout.editSet(0, 0, 1.0, 60));
        assertThrows(IllegalStateException.class, () -> workout.addSet(0));
        assertThrows(IllegalStateException.class,
                () -> workout.addExercise(exercise("walk"), MeasurementType.TIME_DISTANCE));
    }

    @Test
    void measurementSelectorAndRemovalBehaveLikeTheTemplateEditor() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ExerciseSetGroup strength = new ExerciseSetGroup(exercise("squat"));
            strength.addWeightRepSet(30, 8);
            Template template = new Template("Original");
            template.addGroup(strength);
            OngoingWorkout workout = new OngoingWorkout("session", template);
            WorkoutViewModel model = new WorkoutViewModel();
            EditWorkoutController controller = controller(workout, model);
            controller.addExercise("session", exercise("run"), MeasurementType.WEIGHT_REPS);
            WorkoutView view = new WorkoutView(model, controller, () -> fail("Search was not requested"));

            assertEquals(4, find(view, JTextField.class).size());
            assertEquals("Original", workout.getTemplateName());
            assertEquals("Original", template.getName());
            find(view, JCheckBox.class).get(0).doClick(0);
            find(view, JComboBox.class).get(0).setSelectedItem(MeasurementType.TIME_DISTANCE);
            assertFalse(workout.isCompleted(0, 0));
            assertEquals("Time (s)", model.getState().getGroups().get(0).getFirstLabel());
            assertEquals("", find(view, JTextField.class).get(0).getText());

            find(view, JTextField.class).get(0).setText("90");
            find(view, JTextField.class).get(1).setText("1.25");
            find(view, JComboBox.class).get(0).setSelectedItem(MeasurementType.WEIGHT_REPS);
            assertEquals("30.0", find(view, JTextField.class).get(0).getText());
            assertEquals("8", find(view, JTextField.class).get(1).getText());
            find(view, JComboBox.class).get(0).setSelectedItem(MeasurementType.TIME_DISTANCE);
            assertEquals("90", find(view, JTextField.class).get(0).getText());
            assertEquals("1.25", find(view, JTextField.class).get(1).getText());

            click(view, "Add Set");
            find(view, JTextField.class).get(2).setText("bad");
            click(view, "Remove");
            assertEquals(1, workout.getGroup(0).getSetCount());
            assertEquals("bad", find(view, JTextField.class).get(0).getText());
            find(view, JTextField.class).get(2).setText("42");
            click(view, "Remove Exercise");
            assertEquals(1, workout.getGroupCount());
            assertEquals("run", workout.getGroup(0).getExercise().getId());
            assertEquals("42", find(view, JTextField.class).get(0).getText());
            assertEquals(1, template.getGroupCount());
            assertEquals(MeasurementType.WEIGHT_REPS, strength.getMeasurementType());
        });
    }

    private static Exercise exercise(String name) {
        return new Exercise.ExerciseBuilder().id(name).name(name).build();
    }

    private static EditWorkoutController controller(OngoingWorkout workout, WorkoutViewModel model) {
        InMemoryActiveWorkoutStore store = new InMemoryActiveWorkoutStore();
        store.set(workout);
        return new EditWorkoutController(new EditWorkoutInteractor(store, new EditWorkoutPresenter(model)));
    }

    private static void click(WorkoutView view, String label) {
        find(view, JButton.class).stream()
                .filter(button -> label.equals(button.getText()))
                .findFirst().orElseThrow().doClick(0);
    }

    private static <T extends Component> List<T> find(Container container, Class<T> type) {
        List<T> matches = new ArrayList<>();
        for (Component child : container.getComponents()) {
            if (type.isInstance(child)) {
                matches.add(type.cast(child));
            }
            if (child instanceof Container) {
                matches.addAll(find((Container) child, type));
            }
        }
        return matches;
    }
}
