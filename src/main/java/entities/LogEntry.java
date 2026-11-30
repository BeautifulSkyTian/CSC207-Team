package entities;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * An immutable record of a completed workout: which template it came from,
 * when it was performed, and the sets done for each exercise.
 */
public class LogEntry {
    private final String templateName;
    private final LocalDateTime time;
    private final LocalDateTime endTime;
    private final List<LogExerciseSet> exercises;

    public LogEntry(String templateName, LocalDateTime time, List<LogExerciseSet> exercises){
        this(templateName, time, null, exercises);
    }

    public LogEntry(String templateName, LocalDateTime startTime, LocalDateTime endTime,
                    List<LogExerciseSet> exercises) {
        if (endTime != null && endTime.isBefore(startTime)) {
            throw new IllegalArgumentException("Workout end time cannot precede its start time.");
        }
        this.templateName = templateName;
        this.time = startTime;
        this.endTime = endTime;
        if (exercises == null) {
            this.exercises = List.of();
        } else {
            this.exercises = List.copyOf(exercises);
        }
    }

    public String getTemplateName(){
        return templateName;
    }

    public LocalDateTime getTime(){
        return time;
    }

    public LocalDateTime getStartTime() {
        return time;
    }

    public Optional<LocalDateTime> getEndTime() {
        return Optional.ofNullable(endTime);
    }

    public Optional<Duration> getDuration() {
        return getEndTime().map(end -> Duration.between(time, end));
    }

    public List<LogExerciseSet> getExercises(){
        return exercises;
    }
}
