package entities;

/** One set's current measurements and completion state. Null measurements represent blank fields. */
public final class SessionSet {
    private final Double weight;
    private final Integer reps;
    private final Integer time;
    private final Double distance;
    private final boolean completed;
    private final MeasurementType type;

    private SessionSet(Double weight, Integer reps, Integer time, Double distance,
                       boolean completed, MeasurementType type) {
        this.weight = weight;
        this.reps = reps;
        this.time = time;
        this.distance = distance;
        this.completed = completed;
        this.type = type;
    }

    public static SessionSet weightReps(Double weight, Integer reps) {
        return new SessionSet(weight, reps, null, null, false, MeasurementType.WEIGHT_REPS);
    }

    public static SessionSet timeDistance(Integer time, Double distance) {
        return new SessionSet(null, null, time, distance, false, MeasurementType.TIME_DISTANCE);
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

    /** Uses the same numeric requirements as the template editor. */
    public boolean canComplete() {
        if (type == MeasurementType.WEIGHT_REPS) {
            return weight != null && Double.isFinite(weight) && reps != null;
        }
        return time != null && distance != null && Double.isFinite(distance);
    }

    SessionSet withMeasurements(Double decimal, Integer whole) {
        SessionSet edited = type == MeasurementType.WEIGHT_REPS
                ? new SessionSet(decimal, whole, time, distance, false, type)
                : new SessionSet(weight, reps, whole, decimal, false, type);
        return edited.withCompleted(completed && edited.canComplete());
    }

    SessionSet withMeasurementType(MeasurementType measurementType) {
        return new SessionSet(weight, reps, time, distance, false, measurementType);
    }

    public SessionSet withCompleted(boolean checked) {
        if (checked && !canComplete()) {
            throw new IllegalStateException("Fill in both valid measurements before checking this set.");
        }
        return new SessionSet(weight, reps, time, distance, checked, type);
    }
}
