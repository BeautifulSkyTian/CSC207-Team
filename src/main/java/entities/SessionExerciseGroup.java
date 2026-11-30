package entities;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one exercise group within an ongoing workout.
 *
 * Copies the prescribed measurements into session sets with their own completion state.
 */
public class SessionExerciseGroup {

    private final ExerciseSetGroup prescribedGroup;
    private final List<SessionSet> sets;
    private MeasurementType measurementType;

    /**
     * Creates a session exercise group from a template group.
     * All sets are initially incomplete.
     *
     * @param group the exercise group from the template
     */
    public SessionExerciseGroup(ExerciseSetGroup group) {
        if (group == null) {
            throw new IllegalArgumentException(
                    "Exercise group cannot be null");
        }

        // Deep copy to avoid modifying the original template.
        this.prescribedGroup = new ExerciseSetGroup(group);
        this.measurementType = group.getMeasurementType();

        this.sets = new ArrayList<>();

        for (int i = 0; i < group.getSetCount(); i++) {
            if (group.getMeasurementType() == MeasurementType.WEIGHT_REPS) {
                sets.add(SessionSet.weightReps(group.getWeight(i), group.getReps(i)));
            } else {
                sets.add(SessionSet.timeDistance(group.getTime(i), group.getDistance(i)));
            }
        }
    }

    /**
     * Copy constructor.
     * Preserves completion status while keeping independent data.
     */
    public SessionExerciseGroup(SessionExerciseGroup other) {
        if (other == null) {
            throw new IllegalArgumentException(
                    "Session group cannot be null");
        }

        this.prescribedGroup =
                new ExerciseSetGroup(other.prescribedGroup);

        this.sets = new ArrayList<>(other.sets);
        this.measurementType = other.measurementType;
    }

    /**
     * Returns a copy of the prescribed exercise group.
     */
    public ExerciseSetGroup getPrescribedGroup() {
        return new ExerciseSetGroup(prescribedGroup);
    }

    void addBlankSet() {
        sets.add(getMeasurementType() == MeasurementType.WEIGHT_REPS
                ? SessionSet.weightReps(null, null) : SessionSet.timeDistance(null, null));
    }

    void replaceMeasurements(int index, Double decimal, Integer whole) {
        sets.set(index, getSet(index).withMeasurements(decimal, whole));
    }

    void removeSet(int index) {
        sets.remove(index);
    }

    void changeMeasurementType(MeasurementType type) {
        java.util.Objects.requireNonNull(type, "measurement type");
        if (type != measurementType) {
            sets.replaceAll(set -> set.withMeasurementType(type));
            measurementType = type;
        }
    }

    public int getSetCount() {
        return sets.size();
    }

    public Exercise getExercise() {
        return prescribedGroup.getExercise();
    }

    public MeasurementType getMeasurementType() {
        return measurementType;
    }

    /** Returns an immutable snapshot of the specified set. */
    public SessionSet getSet(int setIndex) {
        return sets.get(setIndex);
    }

    /**
     * Marks a set as complete or incomplete.
     *
     * @param setIndex zero-based index of the set
     * @param completed new completion status
     */
    public void setCompleted(int setIndex, boolean completed) {
        sets.set(setIndex, getSet(setIndex).withCompleted(completed));
    }

    /**
     * Returns whether the specified set is completed.
     */
    public boolean isCompleted(int setIndex) {
        return getSet(setIndex).isCompleted();
    }

    /**
     * Returns the number of completed sets in this group.
     */
    public int getCompletedSetCount() {
        int count = 0;

        for (SessionSet set : sets) {
            if (set.isCompleted()) {
                count++;
            }
        }

        return count;
    }

    /**
     * Creates a log record containing only completed sets.
     *
     * Returns null if no sets in this group were completed.
     */
    public LogExerciseSet getCompletedLogExercise() {
        List<Double> weights = new ArrayList<>();
        List<Integer> reps = new ArrayList<>();
        List<Integer> times = new ArrayList<>();
        List<Double> distances = new ArrayList<>();

        for (SessionSet set : sets) {
            if (set.isCompleted()) {
                if (getMeasurementType() == MeasurementType.WEIGHT_REPS) {
                    weights.add(set.getWeight());
                    reps.add(set.getReps());
                } else {
                    times.add(set.getTime());
                    distances.add(set.getDistance());
                }
            }
        }

        if (weights.isEmpty() && times.isEmpty()) {
            return null;
        }

        Exercise exercise = getExercise();

        return new LogExerciseSet(
                exercise.getId(),
                exercise.getName(),
                getMeasurementType(),
                weights,
                reps,
                times,
                distances
        );
    }
}
