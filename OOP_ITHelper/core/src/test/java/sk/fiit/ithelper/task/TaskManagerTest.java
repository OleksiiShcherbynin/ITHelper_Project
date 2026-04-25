package sk.fiit.ithelper.task;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.station.Printer;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Task manager test.
 */
public class TaskManagerTest {

    /**
     * Test task manager flow.
     */
    @Test
    public void testTaskManagerFlow() {
        TaskManager manager = new TaskManager();
        assertTrue(manager.hasTasksLeft());

        Task task = manager.takeNextTask();
        assertNotNull(task);
        assertTrue(manager.hasTasksLeft());
    }

    /**
     * Test assign next task.
     */
    @Test
    public void testAssignNextTask() {
        TaskManager manager = new TaskManager();
        Printer printer = new Printer(0, 0);

        assertTrue(manager.assignNextTask(printer));
        assertTrue(printer.hasTask());

        assertFalse(manager.assignNextTask(printer));

        assertFalse(manager.assignNextTask(null));
    }
}
