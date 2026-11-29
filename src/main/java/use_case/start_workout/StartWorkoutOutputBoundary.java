package use_case.start_workout;

import use_case.workout.WorkoutSnapshot;

/** Receives the initial checklist or the reason a workout could not start. */
public interface StartWorkoutOutputBoundary {
    void prepareSuccessView(WorkoutSnapshot outputData);

    void prepareFailView(String message);
}
