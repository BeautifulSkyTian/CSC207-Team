package use_case.start_workout;

/** Starts a session from a saved template. */
public interface StartWorkoutInputBoundary {
    void execute(StartWorkoutInputData inputData);
}
