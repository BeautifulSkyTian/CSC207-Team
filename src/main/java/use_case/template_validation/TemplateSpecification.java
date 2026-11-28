package use_case.template_validation;

import java.util.Optional;

/** A rule for accepting a workout template based on its name and exercise count. */
@FunctionalInterface
public interface TemplateSpecification {
    /** Returns the reason the rule failed, or an empty result if it passed. */
    Optional<String> firstViolation(String name, int exerciseCount);

    /** Requires both rules to pass, reporting the first failure. */
    default TemplateSpecification and(TemplateSpecification other) {
        return (name, exerciseCount) -> firstViolation(name, exerciseCount)
                .or(() -> other.firstViolation(name, exerciseCount));
    }
}
