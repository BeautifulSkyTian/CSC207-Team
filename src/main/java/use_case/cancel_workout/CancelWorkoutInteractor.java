package use_case.cancel_workout;

import entities.OngoingWorkout;
import use_case.ActiveWorkoutStore;

/** Discards the confirmed active workout. */
public final class CancelWorkoutInteractor implements CancelWorkoutInputBoundary {
    private final ActiveWorkoutStore workouts;
    private final CancelWorkoutOutputBoundary output;

    public CancelWorkoutInteractor(ActiveWorkoutStore workouts, CancelWorkoutOutputBoundary output) {
        this.workouts = workouts;
        this.output = output;
    }

    @Override
    public void execute(String sessionId) {
        OngoingWorkout workout = workouts.get();
        if (workout == null || workout.isFinished() || !workout.getSessionId().equals(sessionId)) {
            output.presentError("This workout is no longer active.");
            return;
        }
        workouts.clear();
        output.cancelSucceeded();
    }
}
