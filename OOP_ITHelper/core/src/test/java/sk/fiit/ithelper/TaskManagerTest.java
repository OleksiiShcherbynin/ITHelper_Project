package sk.fiit.ithelper;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.task.TaskManager;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskManagerTest {

    @Test
    void queueIsNotEmptyAfterCreation() {
        TaskManager manager = new TaskManager();
        boolean result = manager.hasTasksLeft();
        assertTrue(result);
    }
}
