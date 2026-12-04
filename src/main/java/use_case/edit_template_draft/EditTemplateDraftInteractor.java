package use_case.edit_template_draft;

import entities.Exercise;
import entities.MeasurementType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Creates an updated draft after each edit. */
public final class EditTemplateDraftInteractor implements EditTemplateDraftInputBoundary {
    private final EditTemplateDraftOutputBoundary presenter;

    public EditTemplateDraftInteractor(EditTemplateDraftOutputBoundary presenter) {
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void rename(WorkoutTemplateDraft draft, String name) {
        presenter.presentDraft(new WorkoutTemplateDraft(draft.getTemplateId(), name, draft.getGroups()));
    }

    @Override
    public void addExercise(WorkoutTemplateDraft draft, Exercise exercise, MeasurementType measurementType) {
        List<DraftExerciseGroup> groups = new ArrayList<>(draft.getGroups());
        groups.add(new DraftExerciseGroup(UUID.randomUUID(), exercise, measurementType, List.of()));
        presentUpdatedDraft(draft, groups);
    }

    @Override
    public void changeMeasurementType(WorkoutTemplateDraft draft, UUID rowId, MeasurementType measurementType) {
        int rowIndex = findExerciseIndex(draft, rowId);
        if (rowIndex < 0) {
            return;
        }

        List<DraftExerciseGroup> groups = new ArrayList<>(draft.getGroups());
        DraftExerciseGroup row = groups.get(rowIndex);
        groups.set(rowIndex, new DraftExerciseGroup(rowId, row.getExercise(), measurementType, row.getSets()));
        presentUpdatedDraft(draft, groups);
    }

    @Override
    public void removeExercise(WorkoutTemplateDraft draft, UUID rowId) {
        int rowIndex = findExerciseIndex(draft, rowId);
        if (rowIndex < 0) {
            return;
        }

        List<DraftExerciseGroup> groups = new ArrayList<>(draft.getGroups());
        groups.remove(rowIndex);
        presentUpdatedDraft(draft, groups);
    }

    @Override
    public void addSet(WorkoutTemplateDraft draft, UUID rowId) {
        int rowIndex = findExerciseIndex(draft, rowId);
        if (rowIndex < 0) {
            return;
        }

        List<DraftSet> sets = new ArrayList<>(draft.getGroups().get(rowIndex).getSets());
        sets.add(new DraftSet("", ""));
        presentUpdatedSets(draft, rowIndex, sets);
    }

    @Override
    public void updateSet(WorkoutTemplateDraft draft, UUID rowId, int setIndex, DraftSet values) {
        Objects.requireNonNull(values);
        int rowIndex = findExerciseIndex(draft, rowId);
        if (rowIndex < 0 || !checkSetIndex(draft, rowIndex, setIndex)) {
            return;
        }

        List<DraftSet> sets = new ArrayList<>(draft.getGroups().get(rowIndex).getSets());
        sets.set(setIndex, values);
        presentUpdatedSets(draft, rowIndex, sets);
    }

    @Override
    public void removeSet(WorkoutTemplateDraft draft, UUID rowId, int setIndex) {
        int rowIndex = findExerciseIndex(draft, rowId);
        if (rowIndex < 0 || !checkSetIndex(draft, rowIndex, setIndex)) {
            return;
        }

        List<DraftSet> sets = new ArrayList<>(draft.getGroups().get(rowIndex).getSets());
        sets.remove(setIndex);
        presentUpdatedSets(draft, rowIndex, sets);
    }

    private boolean checkSetIndex(WorkoutTemplateDraft draft, int rowIndex, int setIndex) {
        int setCount = draft.getGroups().get(rowIndex).getSetCount();
        if (setIndex < 0 || setIndex >= setCount) {
            presenter.presentFailure("This set is no longer in the draft.");
            return false;
        }
        return true;
    }

    private void presentUpdatedSets(WorkoutTemplateDraft draft, int rowIndex, List<DraftSet> sets) {
        List<DraftExerciseGroup> groups = new ArrayList<>(draft.getGroups());
        DraftExerciseGroup row = groups.get(rowIndex);
        groups.set(rowIndex, new DraftExerciseGroup(row.getRowId(), row.getExercise(), row.getMeasurementType(), sets));
        presentUpdatedDraft(draft, groups);
    }

    private int findExerciseIndex(WorkoutTemplateDraft draft, UUID rowId) {
        List<DraftExerciseGroup> groups = draft.getGroups();
        for (int index = 0; index < groups.size(); index++) {
            if (groups.get(index).getRowId().equals(rowId)) {
                return index;
            }
        }
        presenter.presentFailure("This exercise is no longer in the draft.");
        return -1;
    }

    private void presentUpdatedDraft(WorkoutTemplateDraft draft, List<DraftExerciseGroup> groups) {
        presenter.presentDraft(new WorkoutTemplateDraft(draft.getTemplateId(), draft.getTemplateName(), groups));
    }
}
