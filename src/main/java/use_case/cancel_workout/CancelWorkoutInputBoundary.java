package use_case.cancel_workout;

/** Accepts a request to cancel the session identified by its ID. */
public interface CancelWorkoutInputBoundary {
    void execute(String sessionId);
}
