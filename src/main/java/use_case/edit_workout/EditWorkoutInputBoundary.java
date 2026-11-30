package use_case.edit_workout;

import entities.Exercise;
import entities.MeasurementType;

/** Operations for editing the active workout. */
public interface EditWorkoutInputBoundary {
    void editSet(String sessionId, int group, int set, String first, String second);

    void setCompleted(String sessionId, int group, int set, boolean completed);

    void addSet(String sessionId, int group);

    void addExercise(String sessionId, Exercise exercise, MeasurementType type);
    
    void removeSet(String sessionId, int group, int set);

    void removeExercise(String sessionId, int group);

    void changeMeasurementType(String sessionId, int group, MeasurementType type);

}
