package entities;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OngoingWorkoutTest {

    private static final LocalDateTime START_TIME = LocalDateTime.of(2026, 11, 24, 10, 0);

    @Test
    void newWorkoutPreservesTemplateDetailsAndStartsUnchecked() {
        Template template = new Template("plan-1", "Strength");
        template.addGroup(strengthGroup());

        OngoingWorkout workout = new OngoingWorkout("session-1", template, START_TIME);

        assertEquals("session-1", workout.getSessionId());
        assertEquals("plan-1", workout.getTemplateId());
        assertEquals("Strength", workout.getTemplateName());
        assertEquals(START_TIME, workout.getStartTime());
        assertEquals(1, workout.getGroupCount());
        assertEquals(2, workout.getGroup(0).getSetCount());
        assertFalse(workout.isCompleted(0, 0));
        assertFalse(workout.isCompleted(0, 1));
        assertFalse(workout.isFinished());
        assertEquals(0, workout.getCompletedSetCount());
        assertTrue(workout.getCompletedExercises().isEmpty());
    }

    @Test
    void sessionKeepsItsSnapshotAfterTemplateChanges() {
        ExerciseSetGroup group = strengthGroup();
        Template template = new Template("Original");
        template.addGroup(group);
        OngoingWorkout workout = new OngoingWorkout("session-1", template, START_TIME);

        template.setName("Edited");
        group.setWeight(0, 50.0);
        template.removeGroup(0);

        assertEquals("Original", workout.getTemplateName());
        assertEquals(1, workout.getGroupCount());
        assertEquals(20.0, workout.getGroup(0).getPrescribedGroup().getWeight(0));
    }

    @Test
    void repeatedExercisesHaveIndependentCompletionFlags() {
        ExerciseSetGroup group = strengthGroup();
        Template template = new Template("Repeated exercise");
        template.addGroup(group);
        template.addGroup(group);
        OngoingWorkout workout = new OngoingWorkout("session-1", template, START_TIME);

        workout.setCompleted(0, 1, true);
        workout.setCompleted(0, 1, true);

        assertTrue(workout.isCompleted(0, 1));
        assertFalse(workout.isCompleted(0, 0));
        assertFalse(workout.isCompleted(1, 1));
        assertEquals(1, workout.getCompletedSetCount());

        SessionExerciseGroup copy = workout.getGroup(0);
        assertTrue(copy.isCompleted(1));
        copy.setCompleted(1, false);
        assertTrue(workout.isCompleted(0, 1));

        workout.setCompleted(0, 1, false);
        assertFalse(workout.isCompleted(0, 1));
        assertEquals(0, workout.getCompletedSetCount());
    }

    @Test
    void completedExercisesIncludeBothMeasurementTypesAndOmitUncheckedGroups() {
        Exercise run = new Exercise.ExerciseBuilder().id("run").name("Run").build();
        ExerciseSetGroup cardio = new ExerciseSetGroup(run, MeasurementType.TIME_DISTANCE);
        cardio.addTimeDistanceSet(60, 0.25);
        cardio.addTimeDistanceSet(120, 0.50);
        Template template = new Template("Mixed");
        template.addGroup(strengthGroup());
        template.addGroup(strengthGroup());
        template.addGroup(cardio);
        OngoingWorkout workout = new OngoingWorkout("session-1", template, START_TIME);

        workout.setCompleted(0, 1, true);
        workout.setCompleted(2, 0, true);

        List<LogExerciseSet> completed = workout.getCompletedExercises();
        assertEquals(2, workout.getCompletedSetCount());
        assertEquals(2, completed.size());
        assertEquals(MeasurementType.WEIGHT_REPS, completed.get(0).getMeasurementType());
        assertEquals(List.of(30.0), completed.get(0).getWeights());
        assertEquals(List.of(6), completed.get(0).getReps());
        assertEquals(MeasurementType.TIME_DISTANCE, completed.get(1).getMeasurementType());
        assertEquals(List.of(60), completed.get(1).getTimes());
        assertEquals(List.of(0.25), completed.get(1).getDistances());
    }

    @Test
    void finishedWorkoutRejectsEditsAndSecondFinish() {
        Template template = new Template("Strength");
        template.addGroup(strengthGroup());
        OngoingWorkout workout = new OngoingWorkout("session-1", template, START_TIME);
        workout.setCompleted(0, 0, true);

        workout.markFinished();

        assertTrue(workout.isFinished());
        assertThrows(IllegalStateException.class, () -> workout.setCompleted(0, 0, false));
        assertThrows(IllegalStateException.class, workout::markFinished);
        assertTrue(workout.isCompleted(0, 0));
        assertEquals(1, workout.getCompletedSetCount());
    }

    private static ExerciseSetGroup strengthGroup() {
        Exercise squat = new Exercise.ExerciseBuilder().id("squat").name("Squat").build();
        ExerciseSetGroup group = new ExerciseSetGroup(squat, MeasurementType.WEIGHT_REPS);
        group.addWeightRepSet(20.0, 8);
        group.addWeightRepSet(30.0, 6);
        return group;
    }
}
