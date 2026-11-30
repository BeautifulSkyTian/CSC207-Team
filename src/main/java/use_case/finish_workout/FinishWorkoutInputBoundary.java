package use_case.finish_workout;

/** Accepts a request to finish the session identified by its ID. */
public interface FinishWorkoutInputBoundary {
    void execute(String sessionId);
}
