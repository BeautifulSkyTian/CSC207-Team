package use_case.template_validation;

/** A rule that checks a template's name and number of exercises. */
public interface TemplateSpecification {
    /** Returns an error message if the check fails, or null if it passes. */
    String getError(String name, int exerciseCount);
}
