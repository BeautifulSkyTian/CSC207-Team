package interface_adapter.edit_workout;

import entities.Exercise;
import entities.MeasurementType;
import use_case.edit_workout.EditWorkoutInputBoundary;

/** Sends checklist actions to the active workout use case. */
public final class EditWorkoutController {
    private final EditWorkoutInputBoundary interactor;

    public EditWorkoutController(EditWorkoutInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void editSet(String sessionId, int group, int set, String first, String second) {
        interactor.editSet(sessionId, group, set, first, second);
    }

    public void setCompleted(String sessionId, int group, int set, boolean completed) {
        interactor.setCompleted(sessionId, group, set, completed);
    }

    public void addSet(String sessionId, int group) {
        interactor.addSet(sessionId, group);
    }

    public void addExercise(String sessionId, Exercise exercise, MeasurementType type) {
        interactor.addExercise(sessionId, exercise, type);
    }
    public void removeSet(String sessionId, int group, int set) {
        interactor.removeSet(sessionId, group, set);
    }

    public void removeExercise(String sessionId, int group) {
        interactor.removeExercise(sessionId, group);
    }

    public void changeMeasurementType(String sessionId, int group, MeasurementType type) {
        interactor.changeMeasurementType(sessionId, group, type);
    }

}
