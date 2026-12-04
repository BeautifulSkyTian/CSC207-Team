package interface_adapter.create_template;

import entities.Template;
import interface_adapter.ViewModel;
import use_case.edit_template_draft.WorkoutTemplateDraft;

import java.util.List;

/** Shares the current template draft between the edit and save use cases. */
public final class TemplateEditorViewModel extends ViewModel<TemplateEditorState> {
    public static final String VIEW_NAME = "create template";

    public TemplateEditorViewModel() {
        super(VIEW_NAME, emptyState());
    }

    /** Starts a blank draft. */
    public void startNewDraft() {
        updateState(emptyState());
    }

    /** Opens a saved template for editing. */
    public void startEditing(Template template) {
        updateState(new TemplateEditorState(WorkoutTemplateDraft.fromTemplate(template), null, null));
    }

    /** Updates the state and tells the editor to refresh. */
    public void updateState(TemplateEditorState state) {
        setState(state);
        firePropertyChange();
    }

    private static TemplateEditorState emptyState() {
        return new TemplateEditorState(new WorkoutTemplateDraft("", List.of()), null, null);
    }
}
