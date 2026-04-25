package sk.fiit.ithelper.task;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Task test.
 */
class TaskTest {

    /**
     * Task starts not completed.
     */
    @Test
    void taskStartsNotCompleted() { // Arrange Act Assert
        WifiFixTask task = new WifiFixTask();// A
        boolean result = task.isCompleted();// A
        assertFalse(result);// A
    }

    /**
     * Task is completed when progress reaches duration.
     */
    @Test
    void taskIsCompletedWhenProgressReachesDuration() {
        WifiFixTask task = new WifiFixTask();
        task.progress = task.timeRequired;
        boolean result = task.isCompleted();
        assertTrue(result);
    }


    /**
     * Task difficulty is correct.
     */
    @Test
    void taskDifficultyIsCorrect() {
        ServerMaintenanceTask task = new ServerMaintenanceTask();
        int result = task.getDifficulty();
        assertEquals(2, result);
    }


}
