package interface_adapter.start_workout;

import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import interface_adapter.workout.WorkoutState;
import interface_adapter.workout.WorkoutViewModel;
import use_case.start_workout.StartWorkoutOutputBoundary;
import use_case.workout.WorkoutSnapshot;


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
    public void prepareSuccessView(WorkoutSnapshot outputData) {
        workoutViewModel.setState(WorkoutState.from(outputData));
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

}
