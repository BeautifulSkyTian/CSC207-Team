package use_case.template_validation;

import java.util.Optional;

/** Shared rules for templates entering local storage through the save and import use cases. */
public final class TemplateSpecifications {
    private static final TemplateSpecification HAS_NAME = (name, exerciseCount) -> name.isBlank()
            ? Optional.of("A workout template must have a name.")
            : Optional.empty();

    private static final TemplateSpecification HAS_EXERCISE = (name, exerciseCount) -> exerciseCount < 1
            ? Optional.of("A workout template must contain at least one exercise.")
            : Optional.empty();

    public static final TemplateSpecification READY_TO_SAVE = HAS_NAME.and(HAS_EXERCISE);

    private TemplateSpecifications() {
    }
}
