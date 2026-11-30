package use_case.view_history;

/** Receives the saved history entries or a loading error. */
public interface ViewHistoryOutputBoundary {
    void present(ViewHistoryOutputData data);

    void presentError(String error);
}
