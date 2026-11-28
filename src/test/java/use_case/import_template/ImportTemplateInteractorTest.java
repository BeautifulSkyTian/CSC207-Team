package use_case.import_template;

import data_access.JsonTemplateDataAccessObject;
import entities.Exercise;
import entities.ExerciseSetGroup;
import entities.Template;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class ImportTemplateInteractorTest {
    @TempDir
    Path tempDirectory;

    @Test
    void rejectsANamedTemplateWithoutExercisesBeforeWritingToStorage() throws IOException {
        Path storage = tempDirectory.resolve("templates.json");
        Path source = tempDirectory.resolve("empty-workout.json");
        Files.writeString(source, "{\"name\": \"Empty workout\", \"groups\": []}");
        JsonTemplateDataAccessObject templates = new JsonTemplateDataAccessObject(storage.toString());
        RecordingPresenter presenter = new RecordingPresenter();

        new ImportTemplateInteractor(templates, presenter).execute(new ImportTemplateInputData(source.toString()));

        assertEquals("A workout template must contain at least one exercise.", presenter.failure);
        assertNull(presenter.result);
        assertEquals(List.of(), templates.getAll());
        assertFalse(Files.exists(storage));
    }

    @Test
    void importsAValidTemplateAndPreservesItsIdentity() {
        Path storage = tempDirectory.resolve("templates.json");
        Path source = tempDirectory.resolve("workout.json");
        JsonTemplateDataAccessObject templates = new JsonTemplateDataAccessObject(storage.toString());
        RecordingPresenter presenter = new RecordingPresenter();
        Template original = new Template("Strength");
        Exercise exercise = new Exercise.ExerciseBuilder().id("squat").name("Squat").build();
        ExerciseSetGroup group = new ExerciseSetGroup(exercise);
        group.addWeightRepSet(40.0, 8);
        original.addGroup(group);
        templates.writeToFile(original, source.toString());

        new ImportTemplateInteractor(templates, presenter).execute(new ImportTemplateInputData(source.toString()));

        assertNull(presenter.failure);
        assertEquals("Strength", presenter.result.getImportedName());
        Template saved = new JsonTemplateDataAccessObject(storage.toString()).get("Strength");
        assertEquals(original.getTemplateId(), saved.getTemplateId());
        assertEquals(List.of(8), saved.getGroup(0).getRepsList());
    }

    private static class RecordingPresenter implements ImportTemplateOutputBoundary {
        private ImportTemplateOutputData result;
        private String failure;

        @Override
        public void presentSuccess(ImportTemplateOutputData output) {
            result = output;
            failure = null;
        }

        @Override
        public void presentFailure(String message) {
            result = null;
            failure = message;
        }
    }
}
