package interface_adapter.start_workout;

import entities.MeasurementType;
import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import interface_adapter.workout.WorkoutState;
import interface_adapter.workout.WorkoutViewModel;
import use_case.start_workout.StartWorkoutOutputBoundary;
import use_case.start_workout.StartWorkoutOutputData;

import java.util.ArrayList;
import java.util.List;

/** Updates the workout and home view models after a Start Workout request. */
public class StartWorkoutPresenter implements StartWorkoutOutputBoundary {
    private final WorkoutViewModel workoutViewModel;
    private final HomeViewModel homeViewModel;
    private final ViewManagerModel viewManagerModel;

    public StartWorkoutPresenter(WorkoutViewModel workoutViewModel, HomeViewModel homeViewModel,
                                 ViewManagerModel viewManagerModel) {
        this.workoutViewModel = workoutViewModel;
        this.homeViewModel = homeViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(StartWorkoutOutputData outputData) {
        List<WorkoutState.Group> groups = new ArrayList<>();
        for (StartWorkoutOutputData.Group group : outputData.getGroups()) {
            boolean weightReps = group.getMeasurementType() == MeasurementType.WEIGHT_REPS;
            List<WorkoutState.SetRow> sets = new ArrayList<>();
            for (StartWorkoutOutputData.SetRow row : group.getSets()) {
                sets.add(new WorkoutState.SetRow(
                        weightReps ? display(row.getWeight()) : display(row.getTime()),
                        weightReps ? display(row.getReps()) : display(row.getDistance()),
                        row.isCompleted(), row.canComplete()));
            }
            groups.add(new WorkoutState.Group(group.getExerciseName(),
                    weightReps ? "Weight" : "Time", weightReps ? "Reps" : "Distance", sets));
        }
        workoutViewModel.setState(new WorkoutState(
                outputData.getSessionId(), outputData.getTemplateName(), groups));
        workoutViewModel.firePropertyChange();

        homeViewModel.getState().setError(null);
        homeViewModel.firePropertyChange();
        viewManagerModel.setState(workoutViewModel.getViewName());
        viewManagerModel.firePropertyChange();
    }

    @Override
    public void prepareFailView(String message) {
        HomeState home = homeViewModel.getState();
        home.setMessage(null);
        home.setError(message);
        homeViewModel.firePropertyChange();
    }

    private static String display(Number value) {
        return value == null ? "" : value.toString();
    }
}
