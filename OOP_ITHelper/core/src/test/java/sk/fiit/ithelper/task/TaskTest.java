package sk.fiit.ithelper.task;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void taskStartsNotCompleted() { // Arrange Act Assert
        WifiFixTask task = new WifiFixTask();// A
        boolean result = task.isCompleted();// A
        assertFalse(result);// A
    }

    @Test
    void taskIsCompletedWhenProgressReachesDuration() {
        WifiFixTask task = new WifiFixTask();
        task.progress = task.timeRequired;
        boolean result = task.isCompleted();
        assertTrue(result);
    }


    @Test
    void taskDifficultyIsCorrect() {
        ServerMaintenanceTask task = new ServerMaintenanceTask();
        int result = task.getDifficulty();
        assertEquals(2, result);
    }


}
