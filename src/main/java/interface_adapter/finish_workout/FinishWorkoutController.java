package interface_adapter.finish_workout;

import use_case.finish_workout.FinishWorkoutInputBoundary;

/** Forwards the session ID through the finish workout input boundary. */
public final class FinishWorkoutController {
    private final FinishWorkoutInputBoundary interactor;

    public FinishWorkoutController(FinishWorkoutInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String sessionId) {
        interactor.execute(sessionId);
    }
}
