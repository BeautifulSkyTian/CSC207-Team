package use_case.workout;

import entities.MeasurementType;
import entities.OngoingWorkout;
import entities.SessionExerciseGroup;
import entities.SessionSet;

import java.util.ArrayList;

import java.util.List;

/** Snapshot of the workout checklist. List positions identify groups and sets. */
public final class WorkoutSnapshot {
    private final String sessionId;
    private final String templateName;
    private final List<Group> groups;

    public WorkoutSnapshot(String sessionId, String templateName, List<Group> groups) {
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

    public static final class Group {
        private final String exerciseName;
        private final MeasurementType measurementType;
        private final List<SetRow> sets;

        public Group(String exerciseName, MeasurementType measurementType, List<SetRow> sets) {
            this.exerciseName = exerciseName;
            this.measurementType = measurementType;
            this.sets = List.copyOf(sets);
        }

        public String getExerciseName() {
            return exerciseName;
        }

        public MeasurementType getMeasurementType() {
            return measurementType;
        }

        public List<SetRow> getSets() {
            return sets;
        }
    }

    public static final class SetRow {
        private final Double weight;
        private final Integer reps;
        private final Integer time;
        private final Double distance;
        private final boolean completed;
        private final boolean canComplete;

        public SetRow(Double weight, Integer reps, Integer time, Double distance,
                      boolean completed, boolean canComplete) {
            this.weight = weight;
            this.reps = reps;
            this.time = time;
            this.distance = distance;
            this.completed = completed;
            this.canComplete = canComplete;
        }

        public Double getWeight() {
            return weight;
        }

        public Integer getReps() {
            return reps;
        }

        public Integer getTime() {
            return time;
        }

        public Double getDistance() {
            return distance;
        }

        public boolean isCompleted() {
            return completed;
        }

        public boolean canComplete() {
            return canComplete;
        }
    }
    public static WorkoutSnapshot from(OngoingWorkout workout) {
        List<WorkoutSnapshot.Group> groups = new ArrayList<>();
        for (int groupIndex = 0; groupIndex < workout.getGroupCount(); groupIndex++) {
            SessionExerciseGroup group = workout.getGroup(groupIndex);
            List<WorkoutSnapshot.SetRow> rows = new ArrayList<>();
            for (int setIndex = 0; setIndex < group.getSetCount(); setIndex++) {
                SessionSet set = group.getSet(setIndex);
                rows.add(new WorkoutSnapshot.SetRow(
                        set.getWeight(), set.getReps(), set.getTime(), set.getDistance(),
                        set.isCompleted(), set.canComplete()));
            }
            groups.add(new WorkoutSnapshot.Group(
                    group.getExercise().getName(), group.getMeasurementType(), rows));
        }
        return new WorkoutSnapshot(workout.getSessionId(), workout.getTemplateName(), groups);
    }
}
