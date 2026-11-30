package use_case.finish_workout;

import entities.LogEntry;
import entities.LogExerciseSet;
import entities.OngoingWorkout;
import use_case.ActiveWorkoutStore;
import use_case.LogEntryDataAccessInterface;

import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Saves a completed workout before releasing the active session. */
public final class FinishWorkoutInteractor implements FinishWorkoutInputBoundary {
    private final ActiveWorkoutStore workouts;
    private final LogEntryDataAccessInterface history;
    private final FinishWorkoutOutputBoundary output;
    private final Clock clock;

    public FinishWorkoutInteractor(ActiveWorkoutStore workouts, LogEntryDataAccessInterface history,
                                   FinishWorkoutOutputBoundary output, Clock clock) {
        this.workouts = workouts;
        this.history = history;
        this.output = output;
        this.clock = clock;
    }

    @Override
    public void execute(String sessionId) {
        OngoingWorkout workout = workouts.get();
        if (workout == null || workout.isFinished() || !workout.getSessionId().equals(sessionId)) {
            output.presentError("This workout is no longer active.");
            return;
        }

        List<LogExerciseSet> completed = workout.getCompletedExercises();
        if (completed.isEmpty()) {
            output.presentError("Check at least one set before finishing.");
            return;
        }

        LocalDateTime endTime = LocalDateTime.now(clock);
        if (endTime.isBefore(workout.getStartTime())) {
            output.presentError("The current time is earlier than the workout start time.");
            return;
        }
        LogEntry log = new LogEntry(workout.getTemplateName(), workout.getStartTime(), endTime, completed);
        try {
            history.save(log);
        } catch (UncheckedIOException exception) {
            output.presentError("Could not save your workout. Please try again.");
            return;
        }

        workout.markFinished();
        workouts.clear();
        output.finishSucceeded();
    }
}
