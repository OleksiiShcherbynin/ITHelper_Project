package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LevelManagerTest {

    @Test
    void progressionLogicWorks() {
        LevelManager lm = new LevelManager();
        
        assertEquals(1, lm.getCurrentDay());
        assertEquals(500, lm.getPointsTarget());
        assertEquals(1.0f, lm.getDifficultyMultiplier());
        
        lm.addScore(600);
        assertTrue(lm.isDayComplete());
        assertEquals(600, lm.getDayScore());
        assertEquals(600, lm.getTotalScore());
        
        lm.nextDay();
        assertEquals(2, lm.getCurrentDay());
        assertEquals(1000, lm.getPointsTarget());
        assertEquals(0, lm.getDayScore());
        assertEquals(600, lm.getTotalScore());
    }

    @Test
    void difficultyMultiplierScales() {
        LevelManager lm = new LevelManager();
        float m1 = lm.getDifficultyMultiplier();
        lm.nextDay();
        float m2 = lm.getDifficultyMultiplier();
        assertTrue(m2 < m1);
    }
}
