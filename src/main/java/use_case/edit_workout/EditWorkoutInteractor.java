package use_case.edit_workout;

import entities.Exercise;
import entities.MeasurementType;
import entities.OngoingWorkout;
import use_case.ActiveWorkoutStore;
import use_case.workout.WorkoutSnapshot;

import java.util.function.Consumer;

/** Applies changes to the stored session and publishes the resulting checklist. */
public final class EditWorkoutInteractor implements EditWorkoutInputBoundary {
    private final ActiveWorkoutStore store;
    private final EditWorkoutOutputBoundary output;

    public EditWorkoutInteractor(ActiveWorkoutStore store, EditWorkoutOutputBoundary output) {
        this.store = store;
        this.output = output;
    }

    @Override
    public void editSet(String sessionId, int group, int set, String first, String second) {
        OngoingWorkout workout = activeWorkout(sessionId);
        if (workout == null) {
            return;
        }
        String error = null;
        try {
            boolean strength = workout.getGroup(group).getMeasurementType() == MeasurementType.WEIGHT_REPS;
            String decimalText = (strength ? first : second).strip();
            String wholeText = (strength ? second : first).strip();
            Double decimal = decimalOrNull(decimalText);
            Integer whole = integerOrNull(wholeText);
            workout.editSet(group, set, decimal, whole);
            if (!decimalText.isEmpty() && decimal == null) {
                error = strength ? "Weight must be a finite number." : "Distance must be a finite number.";
            } else if (!wholeText.isEmpty() && whole == null) {
                error = strength ? "Reps must be a whole number." : "Time must be entered in whole seconds.";
            }
        } catch (IndexOutOfBoundsException exception) {
            output.presentError("This set is no longer available.");
            return;
        }
        output.present(WorkoutSnapshot.from(workout), error);
    }

    @Override
    public void setCompleted(String sessionId, int group, int set, boolean completed) {
        update(sessionId, workout -> workout.setCompleted(group, set, completed));
    }

    @Override
    public void addSet(String sessionId, int group) {
        update(sessionId, workout -> workout.addSet(group));
    }

    @Override
    public void addExercise(String sessionId, Exercise exercise, MeasurementType type) {
        update(sessionId, workout -> workout.addExercise(exercise, type));
    }

    @Override
    public void removeSet(String sessionId, int group, int set) {
        update(sessionId, workout -> workout.removeSet(group, set));
    }

    @Override
    public void removeExercise(String sessionId, int group) {
        update(sessionId, workout -> workout.removeExercise(group));
    }

    @Override
    public void changeMeasurementType(String sessionId, int group, MeasurementType type) {
        update(sessionId, workout -> workout.changeMeasurementType(group, type));
    }

    private void update(String sessionId, Consumer<OngoingWorkout> action) {
        OngoingWorkout workout = activeWorkout(sessionId);
        if (workout == null) {
            return;
        }
        try {
            action.accept(workout);
        } catch (IndexOutOfBoundsException exception) {
            output.presentError("This exercise or set is no longer available.");
            return;
        } catch (IllegalStateException exception) {
            output.presentError(exception.getMessage());
            return;
        }
        output.present(WorkoutSnapshot.from(workout), null);
    }

    private OngoingWorkout activeWorkout(String sessionId) {
        OngoingWorkout workout = store.get();
        if (workout == null || workout.isFinished() || !workout.getSessionId().equals(sessionId)) {
            output.presentError("This workout is no longer active.");
            return null;
        }
        return workout;
    }

    private static Double decimalOrNull(String text) {
        try {
            double value = Double.parseDouble(text);
            return Double.isFinite(value) ? value : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static Integer integerOrNull(String text) {
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
