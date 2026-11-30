package use_case;

import entities.OngoingWorkout;

/** Holds the active workout shared by the session use cases. */
public interface ActiveWorkoutStore {
    /** Returns the active workout, or null if none has started. */
    OngoingWorkout get();

    /** Stores the workout as the active session. */
    void set(OngoingWorkout workout);

    /** Discards the active session. */
    void clear();
}
