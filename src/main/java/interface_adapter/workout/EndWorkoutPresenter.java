package interface_adapter.workout;

import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import use_case.cancel_workout.CancelWorkoutOutputBoundary;
import use_case.finish_workout.FinishWorkoutOutputBoundary;

/** Returns users to the template list after Finish or Cancel succeeds. */
public final class EndWorkoutPresenter implements FinishWorkoutOutputBoundary, CancelWorkoutOutputBoundary {
    private final WorkoutViewModel workout;
    private final HomeViewModel home;
    private final ViewManagerModel navigation;

    public EndWorkoutPresenter(WorkoutViewModel workout, HomeViewModel home, ViewManagerModel navigation) {
        this.workout = workout;
        this.home = home;
        this.navigation = navigation;
    }

    @Override
    public void finishSucceeded() {
        returnHome("Workout saved to history.");
    }

    @Override
    public void cancelSucceeded() {
        returnHome("Workout canceled.");
    }

    @Override
    public void presentError(String error) {
        workout.setError(error);
        workout.firePropertyChange();
    }

    private void returnHome(String message) {
        workout.setState(new WorkoutState());
        workout.setError(null);
        workout.firePropertyChange();
        HomeState state = home.getState();
        state.setError(null);
        state.setMessage(message);
        home.firePropertyChange();
        navigation.setState(home.getViewName());
        navigation.firePropertyChange();
    }
}
