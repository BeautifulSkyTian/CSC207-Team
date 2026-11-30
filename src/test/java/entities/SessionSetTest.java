package entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionSetTest {
    @Test
    void incompleteSetsCannotBeChecked() {
        SessionSet strength = SessionSet.weightReps(null, 8);
        SessionSet cardio = SessionSet.timeDistance(120, null);

        assertFalse(strength.canComplete());
        assertFalse(cardio.canComplete());
        assertThrows(IllegalStateException.class, () -> strength.withCompleted(true));
        assertThrows(IllegalStateException.class, () -> cardio.withCompleted(true));
    }

    @Test
    void completeMeasurementsAllowCheckingWithoutChangingTheOriginalSet() {
        SessionSet set = SessionSet.weightReps(0.0, 8);

        assertTrue(set.canComplete());
        assertFalse(set.isCompleted());
        assertTrue(set.withCompleted(true).isCompleted());
        assertFalse(set.isCompleted());
        assertFalse(SessionSet.timeDistance(120, Double.NaN).canComplete());
    }
}
