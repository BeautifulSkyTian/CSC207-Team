package use_case.start_workout;

/** Receives the initial checklist or the reason a workout could not start. */
public interface StartWorkoutOutputBoundary {
    void prepareSuccessView(StartWorkoutOutputData outputData);

    void prepareFailView(String message);
}
