package interface_adapter.search_exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entities.Exercise;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.search_exercise.SearchExerciseOutputData;

class SearchExercisePresenterTest {

    private static Exercise sampleExercise(String id, String name) {
        return new Exercise.ExerciseBuilder()
                .id(id)
                .name(name)
                .build();
    }

    @Test
    void constructor_throwsWhenViewModelIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> new SearchExercisePresenter(null));
    }

    @Test
    void prepareSuccessView_clearsErrorUpdatesExercisesAndFiresPropertyChange() {
        SearchExerciseViewModel viewModel = new SearchExerciseViewModel();
        viewModel.setErrorMessage("Previous error");
        List<String> firedProperties = new ArrayList<>();
        viewModel.addPropertyChangeListener(
                (PropertyChangeEvent evt) -> firedProperties.add(evt.getPropertyName()));

        SearchExercisePresenter presenter = new SearchExercisePresenter(viewModel);
        List<Exercise> matches = List.of(sampleExercise("1", "Bench Press"));
        SearchExerciseOutputData outputData = new SearchExerciseOutputData(matches);

        presenter.prepareSuccessView(outputData);

        assertNull(viewModel.getErrorMessage());
        assertEquals(matches, viewModel.getDisplayedExercises());
        assertEquals(List.of("displayedExercises"), firedProperties);
    }

    @Test
    void prepareDetailView_clearsErrorUpdatesSelectedExerciseAndFiresPropertyChange() {
        SearchExerciseViewModel viewModel = new SearchExerciseViewModel();
        viewModel.setErrorMessage("Previous error");
        List<String> firedProperties = new ArrayList<>();
        viewModel.addPropertyChangeListener(
                (PropertyChangeEvent evt) -> firedProperties.add(evt.getPropertyName()));

        SearchExercisePresenter presenter = new SearchExercisePresenter(viewModel);
        Exercise selected = sampleExercise("7", "Pull Up");

        presenter.prepareDetailView(selected);

        assertNull(viewModel.getErrorMessage());
        assertEquals(selected, viewModel.getSelectedExercise());
        assertEquals(List.of("selectedExercise"), firedProperties);
    }

    @Test
    void prepareFailView_setsErrorMessageAndFiresPropertyChange() {
        SearchExerciseViewModel viewModel = new SearchExerciseViewModel();
        List<String> firedProperties = new ArrayList<>();
        PropertyChangeListener listener =
                (PropertyChangeEvent evt) -> firedProperties.add(evt.getPropertyName());
        viewModel.addPropertyChangeListener(listener);

        SearchExercisePresenter presenter = new SearchExercisePresenter(viewModel);
        presenter.prepareFailView("Network error");

        assertEquals("Network error", viewModel.getErrorMessage());
        assertEquals(List.of("errorMessage"), firedProperties);
    }
}