package entities;

/** One set's current measurements and completion state. Null measurements represent blank fields. */
public final class SessionSet {
    private final Double weight;
    private final Integer reps;
    private final Integer time;
    private final Double distance;
    private final boolean completed;

    private SessionSet(Double weight, Integer reps, Integer time, Double distance, boolean completed) {
        this.weight = weight;
        this.reps = reps;
        this.time = time;
        this.distance = distance;
        this.completed = completed;
    }

    public static SessionSet weightReps(Double weight, Integer reps) {
        return new SessionSet(weight, reps, null, null, false);
    }

    public static SessionSet timeDistance(Integer time, Double distance) {
        return new SessionSet(null, null, time, distance, false);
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
        return (weight != null && Double.isFinite(weight) && reps != null)
                || (time != null && distance != null && Double.isFinite(distance));
    }

    public SessionSet withCompleted(boolean checked) {
        if (checked && !canComplete()) {
            throw new IllegalStateException("Fill in both valid measurements before checking this set.");
        }
        return new SessionSet(weight, reps, time, distance, checked);
    }
}
