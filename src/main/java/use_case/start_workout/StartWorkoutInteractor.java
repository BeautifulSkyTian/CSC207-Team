package use_case.start_workout;

import entities.OngoingWorkout;
import entities.Template;
import use_case.ActiveWorkoutStore;
import use_case.TemplateDataAccessInterface;
import use_case.workout.WorkoutSnapshot;

import java.util.UUID;

/** Creates and stores the active workout from a saved template. */
public class StartWorkoutInteractor implements StartWorkoutInputBoundary {
    private final TemplateDataAccessInterface templates;
    private final ActiveWorkoutStore workouts;
    private final StartWorkoutOutputBoundary presenter;

    public StartWorkoutInteractor(TemplateDataAccessInterface templates, ActiveWorkoutStore workouts,
                                  StartWorkoutOutputBoundary presenter) {
        this.templates = templates;
        this.workouts = workouts;
        this.presenter = presenter;
    }

    @Override
    public void execute(StartWorkoutInputData inputData) {
        if (workouts.get() != null) {
            presenter.prepareFailView("A workout is already active.");
            return;
        }
        String templateName = inputData.getTemplateName();
        Template template = templateName == null || templateName.isBlank()
                ? null : templates.get(templateName);
        if (template == null) {
            presenter.prepareFailView("The selected template is unavailable.");
            return;
        }

        OngoingWorkout workout = new OngoingWorkout(UUID.randomUUID().toString(), template);
        WorkoutSnapshot output = WorkoutSnapshot.from(workout);
        workouts.set(workout);
        presenter.prepareSuccessView(output);
    }

}
