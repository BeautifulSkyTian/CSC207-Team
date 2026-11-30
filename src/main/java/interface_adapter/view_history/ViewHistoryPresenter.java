package interface_adapter.view_history;

import entities.LogEntry;
import entities.LogExerciseSet;
import entities.MeasurementType;
import interface_adapter.ViewManagerModel;
import use_case.view_history.ViewHistoryOutputBoundary;
import use_case.view_history.ViewHistoryOutputData;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;

/** Formats completed workouts for display and opens the history card. */
public final class ViewHistoryPresenter implements ViewHistoryOutputBoundary {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM);

    private final HistoryViewModel history;
    private final ViewManagerModel navigation;

    public ViewHistoryPresenter(HistoryViewModel history, ViewManagerModel navigation) {
        this.history = history;
        this.navigation = navigation;
    }

    @Override
    public void present(ViewHistoryOutputData data) {
        List<LogEntry> entries = data.getEntries();
        if (entries.isEmpty()) {
            show("No completed workouts yet.");
            return;
        }

        StringBuilder text = new StringBuilder();
        for (int index = entries.size() - 1; index >= 0; index--) {
            LogEntry entry = entries.get(index);
            text.append(entry.getTemplateName()).append('\n');
            String timeLabel = entry.getEndTime().isPresent() ? "Started: " : "Recorded: ";
            text.append(timeLabel).append(TIMESTAMP.format(entry.getStartTime())).append('\n');
            entry.getEndTime().ifPresent(end -> text.append("Finished: ").append(TIMESTAMP.format(end)).append('\n'));
            entry.getDuration().ifPresent(duration -> text.append("Duration: ").append(formatDuration(duration))
                    .append('\n'));
            for (LogExerciseSet exercise : entry.getExercises()) {
                text.append(exercise.getExerciseName()).append('\n');
                appendSets(text, exercise);
            }
            text.append('\n');
        }
        show(text.toString());
    }

    @Override
    public void presentError(String error) {
        show(error);
    }

    private void show(String text) {
        history.setState(text);
        history.firePropertyChange();
        navigation.setState(history.getViewName());
        navigation.firePropertyChange();
    }

    private static String formatDuration(Duration duration) {
        long seconds = duration.getSeconds();
        return String.format("%d h %02d min %02d s", seconds / 3600, seconds / 60 % 60, seconds % 60);
    }

    private static void appendSets(StringBuilder text, LogExerciseSet exercise) {
        for (int index = 0; index < exercise.getSetCount(); index++) {
            text.append("  ");
            if (exercise.getMeasurementType() == MeasurementType.WEIGHT_REPS) {
                text.append(exercise.getWeight(index)).append(" kg × ")
                        .append(exercise.getReps(index)).append(" reps");
            } else {
                text.append(exercise.getTime(index)).append(" s · Distance: ").append(exercise.getDistance(index));
            }
            text.append('\n');
        }
    }
}
