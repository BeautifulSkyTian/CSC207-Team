package use_case.start_workout;

/** The selected saved template. */
public final class StartWorkoutInputData {
    private final String templateName;

    public StartWorkoutInputData(String templateName) {
        this.templateName = templateName;
    }

    public String getTemplateName() {
        return templateName;
    }
}
