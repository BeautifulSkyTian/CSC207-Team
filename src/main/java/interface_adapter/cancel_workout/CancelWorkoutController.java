package interface_adapter.cancel_workout;

import use_case.cancel_workout.CancelWorkoutInputBoundary;

/** Forwards the session ID through the cancel workout input boundary. */
public final class CancelWorkoutController {
    private final CancelWorkoutInputBoundary interactor;

    public CancelWorkoutController(CancelWorkoutInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String sessionId) {
        interactor.execute(sessionId);
    }
}
