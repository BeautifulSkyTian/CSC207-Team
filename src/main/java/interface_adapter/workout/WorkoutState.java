package interface_adapter.workout;

import entities.MeasurementType;
import use_case.workout.WorkoutSnapshot;

import java.util.ArrayList;
import java.util.List;

/** Display data for the workout card. List positions identify groups and sets. */
public final class WorkoutState {
    private final String sessionId;
    private final String templateName;
    private final List<Group> groups;

    public WorkoutState() {
        this("", "", List.of());
    }

    public WorkoutState(String sessionId, String templateName, List<Group> groups) {
        this.sessionId = sessionId;
        this.templateName = templateName;
        this.groups = List.copyOf(groups);
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getTemplateName() {
        return templateName;
    }

    public List<Group> getGroups() {
        return groups;
    }

    public static WorkoutState from(WorkoutSnapshot outputData) {
        List<WorkoutState.Group> groups = new ArrayList<>();
        for (WorkoutSnapshot.Group group : outputData.getGroups()) {
            boolean weightReps = group.getMeasurementType() == MeasurementType.WEIGHT_REPS;
            List<WorkoutState.SetRow> sets = new ArrayList<>();
            for (WorkoutSnapshot.SetRow row : group.getSets()) {
                sets.add(new WorkoutState.SetRow(
                        weightReps ? display(row.getWeight()) : display(row.getTime()),
                        weightReps ? display(row.getReps()) : display(row.getDistance()),
                        row.isCompleted(), row.canComplete()));
            }
            groups.add(new WorkoutState.Group(group.getExerciseName(), group.getMeasurementType(),
                    weightReps ? "Weight (kg)" : "Time (s)", weightReps ? "Reps" : "Distance", sets));
        }
        return new WorkoutState(
                outputData.getSessionId(), outputData.getTemplateName(), groups);
    }

    private static String display(Number value) {
        return value == null ? "" : value.toString();
    }

    public static final class Group {
        private final String exerciseName;
        private final MeasurementType measurementType;
        private final String firstLabel;
        private final String secondLabel;
        private final List<SetRow> sets;

        public Group(String exerciseName, MeasurementType measurementType,
                     String firstLabel, String secondLabel, List<SetRow> sets) {
            this.exerciseName = exerciseName;
            this.measurementType = measurementType;
            this.firstLabel = firstLabel;
            this.secondLabel = secondLabel;
            this.sets = List.copyOf(sets);
        }

        public String getExerciseName() {
            return exerciseName;
        }

        public MeasurementType getMeasurementType() {
            return measurementType;
        }

        public String getFirstLabel() {
            return firstLabel;
        }

        public String getSecondLabel() {
            return secondLabel;
        }

        public List<SetRow> getSets() {
            return sets;
        }
    }

    public static final class SetRow {
        private final String firstValue;
        private final String secondValue;
        private final boolean completed;
        private final boolean canComplete;

        public SetRow(String firstValue, String secondValue, boolean completed, boolean canComplete) {
            this.firstValue = firstValue;
            this.secondValue = secondValue;
            this.completed = completed;
            this.canComplete = canComplete;
        }

        public String getFirstValue() {
            return firstValue;
        }

        public String getSecondValue() {
            return secondValue;
        }

        public boolean isCompleted() {
            return completed;
        }

        public boolean canComplete() {
            return canComplete;
        }
    }
}
