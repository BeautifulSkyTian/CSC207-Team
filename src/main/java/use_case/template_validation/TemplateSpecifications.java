package use_case.template_validation;

/** Rules used when saving or importing a template. */
public final class TemplateSpecifications {
    public static final TemplateSpecification READY_TO_SAVE =
            new AndSpecification(new HasName(), new HasExercise());

    private TemplateSpecifications() {
    }

    private static final class HasName implements TemplateSpecification {
        @Override
        public String getError(String name, int exerciseCount) {
            if (name.isBlank()) {
                return "A workout template must have a name.";
            }
            return null;
        }
    }

    private static final class HasExercise implements TemplateSpecification {
        @Override
        public String getError(String name, int exerciseCount) {
            if (exerciseCount < 1) {
                return "A workout template must contain at least one exercise.";
            }
            return null;
        }
    }

    private static final class AndSpecification implements TemplateSpecification {
        private final TemplateSpecification first;
        private final TemplateSpecification second;

        private AndSpecification(TemplateSpecification first, TemplateSpecification second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public String getError(String name, int exerciseCount) {
            String error = first.getError(name, exerciseCount);
            if (error != null) {
                return error;
            }
            return second.getError(name, exerciseCount);
        }
    }
}
