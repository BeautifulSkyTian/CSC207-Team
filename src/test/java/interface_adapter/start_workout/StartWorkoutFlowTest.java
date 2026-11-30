package interface_adapter.start_workout;

import data_access.InMemoryActiveWorkoutStore;
import data_access.JsonTemplateDataAccessObject;
import entities.Exercise;
import entities.ExerciseSetGroup;
import entities.MeasurementType;
import entities.OngoingWorkout;
import entities.Template;
import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.workout.WorkoutViewModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.start_workout.StartWorkoutInteractor;
import view.ViewManager;
import view.WorkoutView;

import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.*;

class StartWorkoutFlowTest {
    @TempDir
    Path directory;

    @Test
    void savedTemplateOpensPrefilledUncheckedChecklist() throws Exception {
        JsonTemplateDataAccessObject templates =
                new JsonTemplateDataAccessObject(directory.resolve("templates.json").toString());
        Exercise squat = new Exercise.ExerciseBuilder().id("squat").name("Squat").build();
        Exercise run = new Exercise.ExerciseBuilder().id("run").name("Run").build();
        ExerciseSetGroup strength = new ExerciseSetGroup(squat, MeasurementType.WEIGHT_REPS);
        strength.addWeightRepSet(30.0, 8);
        ExerciseSetGroup cardio = new ExerciseSetGroup(run, MeasurementType.TIME_DISTANCE);
        cardio.addTimeDistanceSet(120, 0.5);
        Template template = new Template("Mixed");
        template.addGroup(strength);
        template.addGroup(cardio);
        templates.save(template);

        SwingUtilities.invokeAndWait(() -> {
            WorkoutViewModel workoutModel = new WorkoutViewModel();
            HomeViewModel home = new HomeViewModel();
            ViewManagerModel navigation = new ViewManagerModel();
            InMemoryActiveWorkoutStore store = new InMemoryActiveWorkoutStore();
            StartWorkoutController controller = new StartWorkoutController(
                    new StartWorkoutInteractor(templates, store,
                            new StartWorkoutPresenter(workoutModel, home, navigation)));

            CardLayout layout = new CardLayout();
            JPanel cards = new JPanel(layout);
            new ViewManager(cards, layout, navigation);
            JPanel homeCard = new JPanel();
            WorkoutView workoutCard = new WorkoutView(workoutModel);
            cards.add(homeCard, home.getViewName());
            cards.add(workoutCard, workoutCard.getViewName());
            navigation.setState(home.getViewName());
            navigation.firePropertyChange();

            controller.execute("Missing");
            assertNull(store.get());
            assertNotNull(home.getState().getError());
            assertTrue(homeCard.isVisible());

            controller.execute("Mixed");
            OngoingWorkout session = store.get();
            assertNotNull(session);
            assertEquals(session.getSessionId(), workoutModel.getState().getSessionId());
            assertEquals("Mixed", workoutModel.getState().getTemplateName());
            assertTrue(workoutModel.getState().getGroups().get(0).getSets().get(0).canComplete());
            assertNull(home.getState().getError());
            assertTrue(workoutCard.isVisible());
            assertFalse(homeCard.isVisible());
            assertEquals(List.of("30.0", "8", "120", "0.5"),
                    componentsOfType(workoutCard, JTextField.class).stream()
                            .map(JTextField::getText).collect(java.util.stream.Collectors.toList()));
            List<JCheckBox> boxes = componentsOfType(workoutCard, JCheckBox.class);
            assertEquals(2, boxes.size());
            assertTrue(boxes.stream().noneMatch(JCheckBox::isSelected));

            controller.execute("Mixed");
            assertSame(session, store.get());
            assertNotNull(home.getState().getError());
        });
    }

    private static <T extends Component> List<T> componentsOfType(Container container, Class<T> type) {
        List<T> matches = new ArrayList<>();
        for (Component child : container.getComponents()) {
            if (type.isInstance(child)) {
                matches.add(type.cast(child));
            }
            if (child instanceof Container) {
                matches.addAll(componentsOfType((Container) child, type));
            }
        }
        return matches;
    }
}
