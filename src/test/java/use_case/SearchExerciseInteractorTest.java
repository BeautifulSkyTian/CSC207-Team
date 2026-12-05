package use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entities.Exercise;
import entities.FilterCriteria;
import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.search_exercise.SearchExerciseDataAccessInterface;
import use_case.search_exercise.SearchExerciseInputData;
import use_case.search_exercise.SearchExerciseInteractor;
import use_case.search_exercise.SearchExerciseOutputBoundary;
import use_case.search_exercise.SearchExerciseOutputData;

class SearchExerciseInteractorTest {

    private static class FakeDataAccess implements SearchExerciseDataAccessInterface {
        String lastName;
        String lastBodyPart;
        String lastTargetMuscle;
        String lastEquipment;
        String lastExerciseId;
        int searchCalls = 0;
        int detailCalls = 0;
        List<Exercise> searchResult = List.of();
        Exercise detailResult;
        RuntimeException searchException;
        RuntimeException detailException;

        @Override
        public List<Exercise> searchExercises(
                String name,
                String bodyPart,
                String targetMuscle,
                String equipment) {
            searchCalls++;
            this.lastName = name;
            this.lastBodyPart = bodyPart;
            this.lastTargetMuscle = targetMuscle;
            this.lastEquipment = equipment;
            if (searchException != null) {
                throw searchException;
            }
            return searchResult;
        }

        @Override
        public Exercise getExerciseById(String exerciseId) {
            detailCalls++;
            this.lastExerciseId = exerciseId;
            if (detailException != null) {
                throw detailException;
            }
            return detailResult;
        }
    }

    private static class RecordingPresenter implements SearchExerciseOutputBoundary {
        SearchExerciseOutputData lastSuccessData;
        Exercise lastDetailExercise;
        String lastErrorMessage;
        int successCalls = 0;
        int detailCalls = 0;
        int failCalls = 0;

        @Override
        public void prepareSuccessView(SearchExerciseOutputData outputData) {
            successCalls++;
            this.lastSuccessData = outputData;
        }

        @Override
        public void prepareDetailView(Exercise exercise) {
            detailCalls++;
            this.lastDetailExercise = exercise;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failCalls++;
            this.lastErrorMessage = errorMessage;
        }
    }

    private static Exercise sampleExercise(String id, String name) {
        return new Exercise.ExerciseBuilder()
                .id(id)
                .name(name)
                .build();
    }

    @Test
    void constructor_throwsWhenDataAccessIsNull() {
        RecordingPresenter presenter = new RecordingPresenter();

        assertThrows(
                NullPointerException.class,
                () -> new SearchExerciseInteractor(null, presenter));
    }

    @Test
    void constructor_throwsWhenPresenterIsNull() {
        FakeDataAccess dao = new FakeDataAccess();

        assertThrows(
                NullPointerException.class,
                () -> new SearchExerciseInteractor(dao, null));
    }

    @Test
    void executeSearch_nullInputData_callsFailView() {
        FakeDataAccess dao = new FakeDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        SearchExerciseInteractor interactor = new SearchExerciseInteractor(dao, presenter);

        interactor.executeSearch(null);

        assertEquals(1, presenter.failCalls);
        assertEquals(0, presenter.successCalls);
        assertEquals(0, dao.searchCalls);
        assertEquals("Search criteria cannot be null.", presenter.lastErrorMessage);
    }


    @Test
    void executeSearch_normalizesFiltersAndPreparesSuccessView() {
        FakeDataAccess dao = new FakeDataAccess();
        Exercise pushUp = sampleExercise("1", "Push Up");
        dao.searchResult = List.of(pushUp);
        RecordingPresenter presenter = new RecordingPresenter();
        SearchExerciseInteractor interactor = new SearchExerciseInteractor(dao, presenter);

        FilterCriteria criteria = new FilterCriteria("  push  ", "all", "  ", "ALL");
        interactor.executeSearch(new SearchExerciseInputData(criteria));

        assertEquals("push", dao.lastName);
        assertNull(dao.lastBodyPart);
        assertNull(dao.lastTargetMuscle);
        assertNull(dao.lastEquipment);
        assertEquals(1, presenter.successCalls);
        assertEquals(0, presenter.failCalls);
        assertNotNull(presenter.lastSuccessData);
        assertEquals(List.of(pushUp), presenter.lastSuccessData.getMatchingExercises());
    }

    @Test
    void executeSearch_nullGatewayResult_normalizesToEmptyList() {
        FakeDataAccess dao = new FakeDataAccess();
        dao.searchResult = null;
        RecordingPresenter presenter = new RecordingPresenter();
        SearchExerciseInteractor interactor = new SearchExerciseInteractor(dao, presenter);

        FilterCriteria criteria = new FilterCriteria("curl", null, null, null);
        interactor.executeSearch(new SearchExerciseInputData(criteria));

        assertEquals(1, presenter.successCalls);
        assertNotNull(presenter.lastSuccessData);
        assertTrue(presenter.lastSuccessData.getMatchingExercises().isEmpty());
    }

    @Test
    void executeSearch_dataAccessThrows_callsFailView() {
        FakeDataAccess dao = new FakeDataAccess();
        dao.searchException = new RuntimeException("API timeout");
        RecordingPresenter presenter = new RecordingPresenter();
        SearchExerciseInteractor interactor = new SearchExerciseInteractor(dao, presenter);

        FilterCriteria criteria = new FilterCriteria("squat", null, null, null);
        interactor.executeSearch(new SearchExerciseInputData(criteria));

        assertEquals(1, presenter.failCalls);
        assertEquals(0, presenter.successCalls);
        assertEquals("Failed to load exercises: API timeout", presenter.lastErrorMessage);
    }

    @Test
    void selectExercise_nullOrBlankId_callsFailViewWithoutCallingGateway() {
        FakeDataAccess dao = new FakeDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        SearchExerciseInteractor interactor = new SearchExerciseInteractor(dao, presenter);

        interactor.selectExercise(null);
        interactor.selectExercise("   ");

        assertEquals(2, presenter.failCalls);
        assertEquals(0, presenter.detailCalls);
        assertEquals(0, dao.detailCalls);
        assertEquals("Exercise ID cannot be empty.", presenter.lastErrorMessage);
    }

    @Test
    void selectExercise_found_callsPrepareDetailView() {
        FakeDataAccess dao = new FakeDataAccess();
        Exercise squat = sampleExercise("42", "Barbell Squat");
        dao.detailResult = squat;
        RecordingPresenter presenter = new RecordingPresenter();
        SearchExerciseInteractor interactor = new SearchExerciseInteractor(dao, presenter);

        interactor.selectExercise("42");

        assertEquals("42", dao.lastExerciseId);
        assertEquals(1, presenter.detailCalls);
        assertEquals(0, presenter.failCalls);
        assertEquals(squat, presenter.lastDetailExercise);
    }

    @Test
    void selectExercise_notFound_callsFailView() {
        FakeDataAccess dao = new FakeDataAccess();
        dao.detailResult = null;
        RecordingPresenter presenter = new RecordingPresenter();
        SearchExerciseInteractor interactor = new SearchExerciseInteractor(dao, presenter);

        interactor.selectExercise("unknown-id");

        assertEquals(1, presenter.failCalls);
        assertEquals(0, presenter.detailCalls);
        assertEquals("Exercise details could not be found.", presenter.lastErrorMessage);
    }

    @Test
    void selectExercise_dataAccessThrows_callsFailView() {
        FakeDataAccess dao = new FakeDataAccess();
        dao.detailException = new RuntimeException("Connection reset");
        RecordingPresenter presenter = new RecordingPresenter();
        SearchExerciseInteractor interactor = new SearchExerciseInteractor(dao, presenter);

        interactor.selectExercise("12");

        assertEquals(1, presenter.failCalls);
        assertEquals(0, presenter.detailCalls);
        assertEquals(
                "Failed to load exercise details: Connection reset",
                presenter.lastErrorMessage);
    }
}