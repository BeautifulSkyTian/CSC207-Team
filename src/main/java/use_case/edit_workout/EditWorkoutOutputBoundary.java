package use_case.edit_workout;

import use_case.workout.WorkoutSnapshot;

/** Publishes checklist changes and validation feedback. */
public interface EditWorkoutOutputBoundary {
    void present(WorkoutSnapshot snapshot, String error);

    void presentError(String error);
}
