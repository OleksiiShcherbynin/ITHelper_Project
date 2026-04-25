package sk.fiit.ithelper;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.station.InteractiveObject;
import sk.fiit.ithelper.task.TaskManager;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The type Task manager test.
 */
class TaskManagerTest {

    /**
     * Queue is not empty after creation.
     */
    @Test
    void queueIsNotEmptyAfterCreation() {
        TaskManager manager = new TaskManager();
        boolean result = manager.hasTasksLeft();
        assertTrue(result);
    }

    /**
     * Assign next task assigns only when station is valid and free.
     */
    @Test
    void assignNextTaskAssignsOnlyWhenStationIsValidAndFree() {
        TaskManager manager = new TaskManager();
        TestStation station = new TestStation();

        assertTrue(manager.assignNextTask(station));
        assertTrue(station.hasTask());
        assertFalse(manager.assignNextTask(station));
        assertFalse(manager.assignNextTask(null));
    }

    private static final class TestStation extends InteractiveObject {

        private TestStation() {
            super(10f, 10f, "TestStation");
        }

        @Override
        public void interact(Player player, float delta) {
        }

        @Override
        public void update(float delta) {
        }

        @Override
        public void render(SpriteBatch batch) {
        }
    }
}
