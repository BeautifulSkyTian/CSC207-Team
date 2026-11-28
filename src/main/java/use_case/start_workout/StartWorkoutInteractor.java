package use_case.start_workout;

import entities.OngoingWorkout;
import entities.SessionExerciseGroup;
import entities.SessionSet;
import entities.Template;
import use_case.ActiveWorkoutStore;
import use_case.TemplateDataAccessInterface;

import java.util.ArrayList;
import java.util.List;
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
        StartWorkoutOutputData output = snapshot(workout);
        workouts.set(workout);
        presenter.prepareSuccessView(output);
    }

    private static StartWorkoutOutputData snapshot(OngoingWorkout workout) {
        List<StartWorkoutOutputData.Group> groups = new ArrayList<>();
        for (int groupIndex = 0; groupIndex < workout.getGroupCount(); groupIndex++) {
            SessionExerciseGroup group = workout.getGroup(groupIndex);
            List<StartWorkoutOutputData.SetRow> rows = new ArrayList<>();
            for (int setIndex = 0; setIndex < group.getSetCount(); setIndex++) {
                SessionSet set = group.getSet(setIndex);
                rows.add(new StartWorkoutOutputData.SetRow(
                        set.getWeight(), set.getReps(), set.getTime(), set.getDistance(),
                        set.isCompleted(), set.canComplete()));
            }
            groups.add(new StartWorkoutOutputData.Group(
                    group.getExercise().getName(), group.getMeasurementType(), rows));
        }
        return new StartWorkoutOutputData(workout.getSessionId(), workout.getTemplateName(), groups);
    }
}
