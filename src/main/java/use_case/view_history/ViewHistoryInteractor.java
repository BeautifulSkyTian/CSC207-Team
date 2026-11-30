package use_case.view_history;

import use_case.LogEntryDataAccessInterface;

import java.io.UncheckedIOException;

/** Loads completed workouts from the history data source. */
public final class ViewHistoryInteractor implements ViewHistoryInputBoundary {
    private final LogEntryDataAccessInterface history;
    private final ViewHistoryOutputBoundary output;

    public ViewHistoryInteractor(LogEntryDataAccessInterface history, ViewHistoryOutputBoundary output) {
        this.history = history;
        this.output = output;
    }

    @Override
    public void execute() {
        ViewHistoryOutputData data;
        try {
            data = new ViewHistoryOutputData(history.getAll());
        } catch (UncheckedIOException exception) {
            output.presentError("Could not load workout history.");
            return;
        }
        output.present(data);
    }
}
