package use_case.template_validation;

/** Rules used when saving or importing a template. */
public final class TemplateSpecifications {
    private static final TemplateSpecification HAS_NAME = (name, exerciseCount) -> {
        if (name.isBlank()) {
            return "A workout template must have a name.";
        }
        return null;
    };

    private static final TemplateSpecification HAS_EXERCISE = (name, exerciseCount) -> {
        if (exerciseCount < 1) {
            return "A workout template must contain at least one exercise.";
        }
        return null;
    };

    public static final TemplateSpecification READY_TO_SAVE = HAS_NAME.and(HAS_EXERCISE);

    private TemplateSpecifications() {
    }
}
