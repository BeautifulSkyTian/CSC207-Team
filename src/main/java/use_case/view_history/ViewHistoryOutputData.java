package use_case.view_history;

import entities.LogEntry;

import java.util.List;

/** Read-only result containing the saved workout records. */
public final class ViewHistoryOutputData {
    private final List<LogEntry> entries;

    public ViewHistoryOutputData(List<LogEntry> entries) {
        this.entries = List.copyOf(entries);
    }

    public List<LogEntry> getEntries() {
        return entries;
    }
}
