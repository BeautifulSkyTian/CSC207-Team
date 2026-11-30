package interface_adapter.workout;

import data_access.InMemoryActiveWorkoutStore;
import data_access.JsonLogEntryDataAccessObject;
import entities.Exercise;
import entities.ExerciseSetGroup;
import entities.LogEntry;
import entities.MeasurementType;
import entities.OngoingWorkout;
import entities.Template;
import interface_adapter.ViewManagerModel;
import interface_adapter.cancel_workout.CancelWorkoutController;
import interface_adapter.finish_workout.FinishWorkoutController;
import interface_adapter.home.HomeViewModel;
import interface_adapter.view_history.HistoryViewModel;
import interface_adapter.view_history.ViewHistoryController;
import interface_adapter.view_history.ViewHistoryPresenter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.cancel_workout.CancelWorkoutInteractor;
import use_case.finish_workout.FinishWorkoutInteractor;
import use_case.view_history.ViewHistoryInteractor;
import use_case.workout.WorkoutSnapshot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EndWorkoutFlowTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 11, 30, 10, 0);
    private static final LocalDateTime END = START.plusMinutes(25);
    private static final Clock CLOCK = Clock.fixed(END.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @TempDir
    Path directory;

    @Test
    void finishSavesOnlyCheckedSetsAndCancelLeavesHistoryUnchanged() {
        Path path = directory.resolve("logs.json");
        JsonLogEntryDataAccessObject history = new JsonLogEntryDataAccessObject(path.toString());
        InMemoryActiveWorkoutStore store = new InMemoryActiveWorkoutStore();
        WorkoutViewModel workoutModel = new WorkoutViewModel();
        HomeViewModel homeModel = new HomeViewModel();
        ViewManagerModel navigation = new ViewManagerModel();
        navigation.setState(workoutModel.getViewName());
        EndWorkoutPresenter presenter = new EndWorkoutPresenter(workoutModel, homeModel, navigation);
        FinishWorkoutController finish =
                new FinishWorkoutController(new FinishWorkoutInteractor(store, history, presenter, CLOCK));
        CancelWorkoutController cancel = new CancelWorkoutController(new CancelWorkoutInteractor(store, presenter));

        OngoingWorkout workout = workout("first");
        store.set(workout);
        workoutModel.setState(WorkoutState.from(WorkoutSnapshot.from(workout)));
        finish.execute("first");
        assertSame(workout, store.get());
        assertEquals(workoutModel.getViewName(), navigation.getState());
        assertTrue(history.getAll().isEmpty());
        assertNotNull(workoutModel.getError());

        workout.editSet(0, 0, 25.0, 10);
        workout.setCompleted(0, 0, true);
        workout.setCompleted(1, 0, true);
        finish.execute("first");
        assertTrue(workout.isFinished());
        assertNull(store.get());
        assertEquals(homeModel.getViewName(), navigation.getState());
        assertEquals("", workoutModel.getState().getSessionId());
        assertEquals("Workout saved to history.", homeModel.getState().getMessage());

        finish.execute("first");
        assertEquals(1, history.getAll().size());
        LogEntry entry = new JsonLogEntryDataAccessObject(path.toString()).getAll().get(0);
        assertEquals(START, entry.getStartTime());
        assertEquals(END, entry.getEndTime().orElseThrow());
        assertEquals(Duration.ofMinutes(25), entry.getDuration().orElseThrow());
        assertEquals(List.of(25.0), entry.getExercises().get(0).getWeights());
        assertEquals(List.of(10), entry.getExercises().get(0).getReps());
        assertEquals(List.of(90), entry.getExercises().get(1).getTimes());

        OngoingWorkout abandoned = workout("second");
        abandoned.setCompleted(0, 0, true);
        store.set(abandoned);
        navigation.setState(workoutModel.getViewName());
        cancel.execute("first");
        assertSame(abandoned, store.get());
        assertEquals(workoutModel.getViewName(), navigation.getState());
        cancel.execute("second");
        assertNull(store.get());
        assertEquals(homeModel.getViewName(), navigation.getState());
        assertEquals("Workout canceled.", homeModel.getState().getMessage());
        assertEquals(1, new JsonLogEntryDataAccessObject(path.toString()).getAll().size());

        HistoryViewModel historyModel = new HistoryViewModel();
        ViewHistoryController openHistory = new ViewHistoryController(
                new ViewHistoryInteractor(history, new ViewHistoryPresenter(historyModel, navigation)));
        openHistory.execute();
        assertEquals(historyModel.getViewName(), navigation.getState());
        assertTrue(historyModel.getState().contains("Duration: 0 h 25 min 00 s"));
        assertTrue(historyModel.getState().contains("25.0 kg × 10 reps"));
        assertTrue(historyModel.getState().contains("90 s"));
        assertFalse(historyModel.getState().contains("50.0 kg"));
    }

    @Test
    void failedDiskWriteLeavesSessionAndHistoryIntactUntilRetry() throws IOException {
        Path path = directory.resolve("blocked/logs.json");
        JsonLogEntryDataAccessObject history = new JsonLogEntryDataAccessObject(path.toString());
        Files.createFile(path.getParent());

        InMemoryActiveWorkoutStore store = new InMemoryActiveWorkoutStore();
        OngoingWorkout workout = workout("retry");
        workout.setCompleted(0, 0, true);
        store.set(workout);
        WorkoutViewModel model = new WorkoutViewModel();
        FinishWorkoutInteractor finish = new FinishWorkoutInteractor(store, history,
                new EndWorkoutPresenter(model, new HomeViewModel(), new ViewManagerModel()), CLOCK);

        finish.execute("retry");
        assertSame(workout, store.get());
        assertTrue(workout.isCompleted(0, 0));
        assertFalse(workout.isFinished());
        assertTrue(history.getAll().isEmpty());
        assertTrue(model.getError().contains("Please try again"));

        Files.delete(path.getParent());
        finish.execute("retry");
        assertNull(store.get());
        assertEquals(1, history.getAll().size());
        assertEquals(1, new JsonLogEntryDataAccessObject(path.toString()).getAll().size());
    }

    private static OngoingWorkout workout(String id) {
        Exercise squat = new Exercise.ExerciseBuilder().id("squat").name("Squat").build();
        Exercise run = new Exercise.ExerciseBuilder().id("run").name("Run").build();
        ExerciseSetGroup strength = new ExerciseSetGroup(squat, MeasurementType.WEIGHT_REPS);
        strength.addWeightRepSet(30.0, 8);
        strength.addWeightRepSet(50.0, 5);
        ExerciseSetGroup cardio = new ExerciseSetGroup(run, MeasurementType.TIME_DISTANCE);
        cardio.addTimeDistanceSet(90, 0.3);
        Template template = new Template("Mixed workout");
        template.addGroup(strength);
        template.addGroup(cardio);
        return new OngoingWorkout(id, template, START);
    }
}
