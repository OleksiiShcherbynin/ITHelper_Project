package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Level manager test.
 */
class LevelManagerTest {

    /**
     * Progression logic works.
     */
    @Test
    void progressionLogicWorks() {
        LevelManager lm = new LevelManager();

        assertEquals(1, lm.getCurrentDay());
        assertEquals(600, lm.getPointsTarget());
        assertEquals(1.0f, lm.getDifficultyMultiplier());

        lm.addScore(600);
        assertTrue(lm.isDayComplete());
        assertEquals(600, lm.getDayScore());
        assertEquals(600, lm.getTotalScore());

        lm.nextDay();
        assertEquals(2, lm.getCurrentDay());
        assertEquals(1200, lm.getPointsTarget());
        assertEquals(0, lm.getDayScore());
        assertEquals(600, lm.getTotalScore());
    }

    /**
     * Difficulty multiplier scales.
     */
    @Test
    void difficultyMultiplierScales() {
        LevelManager lm = new LevelManager();
        float m1 = lm.getDifficultyMultiplier();
        lm.nextDay();
        float m2 = lm.getDifficultyMultiplier();
        assertTrue(m2 < m1);
    }
}
