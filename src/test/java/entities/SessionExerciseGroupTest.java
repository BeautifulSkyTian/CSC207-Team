package entities;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SessionExerciseGroupTest {

    @Test
    void setsStartUncheckedAndCanBeCheckedAndUnchecked() {
        SessionExerciseGroup group = new SessionExerciseGroup(strengthGroup());

        assertEquals(3, group.getSetCount());
        assertEquals(0, group.getCompletedSetCount());
        assertFalse(group.isCompleted(0));
        assertFalse(group.isCompleted(1));
        assertFalse(group.isCompleted(2));
        assertNull(group.getCompletedLogExercise());

        group.setCompleted(1, true);
        assertTrue(group.isCompleted(1));
        assertFalse(group.isCompleted(0));
        assertFalse(group.isCompleted(2));
        assertEquals(1, group.getCompletedSetCount());

        group.setCompleted(1, false);
        assertFalse(group.isCompleted(1));
        assertEquals(0, group.getCompletedSetCount());
        assertNull(group.getCompletedLogExercise());
    }

    @Test
    void prescribedGroupIsCopiedOnInputAndOutput() {
        ExerciseSetGroup source = strengthGroup();
        SessionExerciseGroup group = new SessionExerciseGroup(source);

        source.setWeight(0, 99.0);
        source.removeSet(1);
        ExerciseSetGroup returned = group.getPrescribedGroup();
        returned.setReps(0, 99);
        returned.removeSet(0);

        ExerciseSetGroup snapshot = group.getPrescribedGroup();
        assertEquals(3, group.getSetCount());
        assertEquals(20.0, snapshot.getWeight(0));
        assertEquals(8, snapshot.getReps(0));
    }

    @Test
    void copyConstructorPreservesCompletionAndKeepsFlagsIndependent() {
        SessionExerciseGroup original = new SessionExerciseGroup(strengthGroup());
        original.setCompleted(0, true);

        SessionExerciseGroup copy = new SessionExerciseGroup(original);

        assertEquals(3, copy.getSetCount());
        assertTrue(copy.isCompleted(0));
        assertFalse(copy.isCompleted(1));
        copy.setCompleted(0, false);
        original.setCompleted(1, true);
        assertTrue(original.isCompleted(0));
        assertFalse(copy.isCompleted(1));
        assertEquals(0, copy.getCompletedSetCount());
    }

    @Test
    void weightRepLogKeepsOnlyCheckedSetsInPrescriptionOrder() {
        SessionExerciseGroup group = new SessionExerciseGroup(strengthGroup());
        group.setCompleted(2, true);
        group.setCompleted(0, true);

        LogExerciseSet log = group.getCompletedLogExercise();

        assertEquals("squat", log.getExerciseId());
        assertEquals("Squat", log.getExerciseName());
        assertEquals(MeasurementType.WEIGHT_REPS, log.getMeasurementType());
        assertEquals(2, log.getSetCount());
        assertEquals(List.of(20.0, 40.0), log.getWeights());
        assertEquals(List.of(8, 4), log.getReps());
        assertTrue(log.getTimes().isEmpty());
        assertTrue(log.getDistances().isEmpty());
    }

    @Test
    void timeDistanceLogKeepsOnlyCheckedSets() {
        Exercise run = new Exercise.ExerciseBuilder().id("run").name("Run").build();
        ExerciseSetGroup cardio = new ExerciseSetGroup(run, MeasurementType.TIME_DISTANCE);
        cardio.addTimeDistanceSet(60, 0.25);
        cardio.addTimeDistanceSet(120, 0.50);
        SessionExerciseGroup group = new SessionExerciseGroup(cardio);
        group.setCompleted(1, true);

        LogExerciseSet log = group.getCompletedLogExercise();

        assertEquals("run", log.getExerciseId());
        assertEquals("Run", log.getExerciseName());
        assertEquals(MeasurementType.TIME_DISTANCE, log.getMeasurementType());
        assertEquals(1, log.getSetCount());
        assertEquals(List.of(120), log.getTimes());
        assertEquals(List.of(0.50), log.getDistances());
        assertTrue(log.getWeights().isEmpty());
        assertTrue(log.getReps().isEmpty());
    }

    private static ExerciseSetGroup strengthGroup() {
        Exercise squat = new Exercise.ExerciseBuilder().id("squat").name("Squat").build();
        ExerciseSetGroup group = new ExerciseSetGroup(squat, MeasurementType.WEIGHT_REPS);
        group.addWeightRepSet(20.0, 8);
        group.addWeightRepSet(30.0, 6);
        group.addWeightRepSet(40.0, 4);
        return group;
    }
}
