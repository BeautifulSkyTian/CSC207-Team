package interface_adapter.search_exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entities.FilterCriteria;
import org.junit.jupiter.api.Test;
import use_case.search_exercise.SearchExerciseInputBoundary;
import use_case.search_exercise.SearchExerciseInputData;

class SearchExerciseControllerTest {

    private static class RecordingInputBoundary implements SearchExerciseInputBoundary {
        SearchExerciseInputData lastSearchInputData;
        String lastSelectedExerciseId;
        int executeSearchCalls = 0;
        int selectExerciseCalls = 0;

        @Override
        public void executeSearch(SearchExerciseInputData inputData) {
            executeSearchCalls++;
            this.lastSearchInputData = inputData;
        }

        @Override
        public void selectExercise(String exerciseId) {
            selectExerciseCalls++;
            this.lastSelectedExerciseId = exerciseId;
        }
    }

    @Test
    void constructor_throwsWhenInteractorIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> new SearchExerciseController(null));
    }

    @Test
    void search_wrapsFiltersInInputDataAndDelegatesToInteractor() {
        RecordingInputBoundary interactor = new RecordingInputBoundary();
        SearchExerciseController controller = new SearchExerciseController(interactor);

        controller.search("press", "chest", "pectorals", "barbell");

        assertEquals(1, interactor.executeSearchCalls);
        assertEquals(0, interactor.selectExerciseCalls);
        assertNotNull(interactor.lastSearchInputData);

        FilterCriteria criteria = interactor.lastSearchInputData.getCriteria();
        assertNotNull(criteria);
        assertEquals("press", criteria.getNameQuery());
        assertEquals("chest", criteria.getBodyPart());
        assertEquals("pectorals", criteria.getTargetMuscle());
        assertEquals("barbell", criteria.getEquipment());
    }

    @Test
    void selectExercise_delegatesExerciseIdToInteractor() {
        RecordingInputBoundary interactor = new RecordingInputBoundary();
        SearchExerciseController controller = new SearchExerciseController(interactor);

        controller.selectExercise("ex_99");

        assertEquals(1, interactor.selectExerciseCalls);
        assertEquals(0, interactor.executeSearchCalls);
        assertEquals("ex_99", interactor.lastSelectedExerciseId);
    }
}