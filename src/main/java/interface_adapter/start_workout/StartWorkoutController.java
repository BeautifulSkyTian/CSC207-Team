package interface_adapter.start_workout;

import use_case.start_workout.StartWorkoutInputBoundary;
import use_case.start_workout.StartWorkoutInputData;

/** Sends the selected template to the Start Workout use case. */
public class StartWorkoutController {
    private final StartWorkoutInputBoundary interactor;

    public StartWorkoutController(StartWorkoutInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String templateName) {
        interactor.execute(new StartWorkoutInputData(templateName));
    }
}
