package use_case.finish_workout;

/** Reports the outcome of the finish workout request. */
public interface FinishWorkoutOutputBoundary {
    void finishSucceeded();

    void presentError(String error);
}
