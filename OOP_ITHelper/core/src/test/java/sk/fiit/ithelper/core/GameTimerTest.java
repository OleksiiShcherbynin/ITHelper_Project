package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTimerTest {

    @Test
    void timerCountsWholeSecondsOnly() {
        GameTimer timer = new GameTimer();

        timer.update(0.4f);
        timer.update(0.4f);
        timer.update(0.4f);

        assertEquals(1, timer.getTotalSeconds());
    }

    @Test
    void timerPauseAndResumeWork() {
        GameTimer timer = new GameTimer();

        timer.pause();
        timer.update(2f);
        assertEquals(0, timer.getTotalSeconds());
        assertFalse(timer.isRunning());

        timer.resume();
        timer.update(1f);
        assertEquals(1, timer.getTotalSeconds());
        assertTrue(timer.isRunning());
    }

    @Test
    void timerResetOverloadsWorkAndFormatIsStable() {
        GameTimer timer = new GameTimer();

        timer.update(5f);
        timer.reset();
        assertEquals(0, timer.getTotalSeconds());

        timer.reset(125);
        assertEquals(125, timer.getTotalSeconds());
        assertEquals("02:05", timer.toString());
    }
}

