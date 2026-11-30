package interface_adapter.view_history;

import use_case.view_history.ViewHistoryInputBoundary;

/** Requests the completed workout history. */
public final class ViewHistoryController {
    private final ViewHistoryInputBoundary interactor;

    public ViewHistoryController(ViewHistoryInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
