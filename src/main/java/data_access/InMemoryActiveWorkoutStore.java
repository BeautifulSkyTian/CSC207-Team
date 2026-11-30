package data_access;

import entities.OngoingWorkout;
import use_case.ActiveWorkoutStore;

/** Stores the active workout for the lifetime of the running app. */
public class InMemoryActiveWorkoutStore implements ActiveWorkoutStore {
    private OngoingWorkout workout;

    @Override
    public OngoingWorkout get() {
        return workout;
    }

    @Override
    public void set(OngoingWorkout workout) {
        this.workout = workout;
    }

    @Override
    public void clear() {
        workout = null;
    }
}
