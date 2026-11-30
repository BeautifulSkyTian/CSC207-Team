package interface_adapter.edit_workout;

import interface_adapter.workout.WorkoutState;
import interface_adapter.workout.WorkoutViewModel;
import use_case.edit_workout.EditWorkoutOutputBoundary;
import use_case.workout.WorkoutSnapshot;

/** Refreshes the workout card and publishes validation feedback. */
public final class EditWorkoutPresenter implements EditWorkoutOutputBoundary {
    private final WorkoutViewModel viewModel;

    public EditWorkoutPresenter(WorkoutViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(WorkoutSnapshot snapshot, String error) {
        viewModel.setState(WorkoutState.from(snapshot));
        viewModel.setError(error);
        viewModel.firePropertyChange();
    }

    @Override
    public void presentError(String error) {
        viewModel.setError(error);
        viewModel.firePropertyChange();
    }
}
