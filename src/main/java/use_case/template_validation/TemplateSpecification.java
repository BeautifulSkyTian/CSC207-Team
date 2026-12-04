package use_case.template_validation;

/** A rule that checks a template's name and number of exercises. */
@FunctionalInterface
public interface TemplateSpecification {
    /** Returns an error message if the check fails, or null if it passes. */
    String getError(String name, int exerciseCount);

    /** Requires both rules to pass, reporting the first failure. */
    default TemplateSpecification and(TemplateSpecification other) {
        return (name, exerciseCount) -> {
            String error = getError(name, exerciseCount);
            if (error != null) {
                return error;
            }
            return other.getError(name, exerciseCount);
        };
    }
}
