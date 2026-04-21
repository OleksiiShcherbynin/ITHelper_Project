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

class TaskCoverageTest {

    @Test
    void wifiTaskProcessAndResetWork() {
        WifiFixTask task = new WifiFixTask();
        Player player = new Player(0f, 0f);

        task.process(player);
        assertTrue(task.getProgress() > 0f);

        task.reset();
        assertTrue(task.getProgress() == 0f);

        task.reset(1f);
        assertFalse(task.isCompleted());
        assertTrue(task.toString().contains("Wi-Fi Fix"));
    }

    @Test
    void serverAndPrinterTasksAdvanceProgress() {
        Player player = new Player(0f, 0f);
        ServerMaintenanceTask serverTask = new ServerMaintenanceTask();
        PrinterRepairTask printerTask = new PrinterRepairTask();

        serverTask.process(player);
        printerTask.process(player);

        assertTrue(serverTask.getProgress() > 0f);
        assertTrue(printerTask.getProgress() > 0f);
    }

    @Test
    void taskManagerAssignsTaskToStation() {
        TaskManager manager = new TaskManager();
        TestStation station = new TestStation();

        manager.assignNextTask(station);

        assertTrue(station.hasTask());
        assertFalse(station.isAvailable());
        assertTrue(manager.hasTasksLeft());
    }

    @Test
    void taskManagerHandlesEmptyQueueSafely() throws Exception {
        TaskManager manager = new TaskManager();
        TestStation station = new TestStation();

        Field queueField = TaskManager.class.getDeclaredField("Queue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Queue<Task> queue = (Queue<Task>) queueField.get(manager);
        queue.clear();

        manager.assignNextTask(station);

        assertFalse(station.hasTask());
        assertTrue(station.isAvailable());
        assertFalse(manager.hasTasksLeft());
    }

    @Test
    void placeholderTaskClassesCanBeCreated() {
        assertNotNull(new NetworkTask());
        assertNotNull(new HardwareTask());
    }

    private static final class TestStation extends InteractiveObject {

        private TestStation() {
            super(10f, 10f, "TestStation");
        }

        @Override
        public void interact(Player player) {
        }

        @Override
        public void update(float delta) {
        }

        @Override
        public void render(SpriteBatch batch) {
        }

        boolean hasTask() {
            return curTask != null;
        }
    }
}

