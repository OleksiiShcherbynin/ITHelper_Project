package sk.fiit.ithelper.task;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.station.InteractiveObject;

import java.lang.reflect.Field;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The type Task coverage test.
 */
class TaskCoverageTest {

    /**
     * Wifi task process and reset work.
     */
    @Test
    void wifiTaskProcessAndResetWork() {
        WifiFixTask task = new WifiFixTask();
        Player player = new Player(0f, 0f);

        task.process(player, 0.1f);
        assertTrue(task.getProgress() > 0f);

        task.reset();
        assertTrue(task.getProgress() == 0f);

        task.reset(1f);
        assertFalse(task.isCompleted());
        assertTrue(task.toString().contains("Wi-Fi Fix"));
    }

    /**
     * Server and printer tasks advance progress.
     */
    @Test
    void serverAndPrinterTasksAdvanceProgress() {
        Player player = new Player(0f, 0f);
        ServerMaintenanceTask serverTask = new ServerMaintenanceTask();
        PrinterRepairTask printerTask = new PrinterRepairTask();

        serverTask.process(player, 0.1f);
        printerTask.process(player, 0.1f);

        assertTrue(serverTask.getProgress() > 0f);
        assertTrue(printerTask.getProgress() > 0f);
    }

    /**
     * Task manager assigns task to station.
     */
    @Test
    void taskManagerAssignsTaskToStation() {
        TaskManager manager = new TaskManager();
        TestStation station = new TestStation();

        manager.assignNextTask(station);

        assertTrue(station.hasTask());
        assertFalse(station.isAvailable());
        assertTrue(manager.hasTasksLeft());
    }

    /**
     * Task manager handles empty queue safely.
     *
     * @throws Exception the exception
     */
    @Test
    void taskManagerHandlesEmptyQueueSafely() throws Exception {
        TaskManager manager = new TaskManager();
        TestStation station = new TestStation();

        Field queueField = TaskManager.class.getDeclaredField("Queue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Queue<Task> queue = (Queue<Task>) queueField.get(manager);
        queue.clear();

        boolean assigned = manager.assignNextTask(station);

        assertTrue(assigned);
        assertTrue(station.hasTask());
        assertFalse(station.isAvailable());
        assertTrue(manager.hasTasksLeft());
    }

    /**
     * Placeholder task classes can be created.
     */
    @Test
    void placeholderTaskClassesCanBeCreated() {
        assertNotNull(new NetworkTask());
        assertNotNull(new HardwareTask());
    }

    /**
     * Station interaction processes task and completes safely.
     */
    @Test
    void stationInteractionProcessesTaskAndCompletesSafely() {
        TestStation station = new TestStation();
        Player player = new Player(0f, 0f);

        station.assignTask(new QuickTask());
        station.interact(player, 0.1f);

        assertFalse(station.hasTask());
        assertTrue(station.isAvailable());
    }

    /**
     * Station interaction without task does not throw.
     */
    @Test
    void stationInteractionWithoutTaskDoesNotThrow() {
        TestStation station = new TestStation();
        Player player = new Player(0f, 0f);

        station.interact(player, 0.1f);

        assertFalse(station.hasTask());
        assertTrue(station.isAvailable());
    }

    private static final class TestStation extends InteractiveObject {

        private TestStation() {
            super(10f, 10f, "TestStation");
        }

        @Override
        public void interact(Player player, float delta) {
            super.interact(player, 0.1f);
        }

        @Override
        public void update(float delta) {
        }

        @Override
        public void render(SpriteBatch batch) {
        }
    }

    private static final class QuickTask extends Task {

        private QuickTask() {
            super("Quick", 1, 0.1f);
        }

        @Override
        public void process(Player player, float delta) {
            progress = timeRequired;
        }

        @Override
        public String getTargetStationName() {
            return "TestStation";
        }
    }
}

