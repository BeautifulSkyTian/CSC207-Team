package use_case.cancel_workout;

/** Reports the outcome of the cancel workout request. */
public interface CancelWorkoutOutputBoundary {
    void cancelSucceeded();

    void presentError(String error);
}
