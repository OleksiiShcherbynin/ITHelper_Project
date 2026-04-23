package sk.fiit.ithelper.core;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.station.InteractiveObject;
import sk.fiit.ithelper.task.TaskManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NpcSpawnSystemTest {

    @Test
    void spawnsNpcAndDeliversTaskToFirstFreeStation() {
        NpcSpawnSystem system = new NpcSpawnSystem(999f, 1, 2.5f, 500f);
        TaskManager manager = new TaskManager();
        TestStation busy = new TestStation(300f, 420f, true);
        TestStation free = new TestStation(100f, 420f, false);

        assertTrue(system.trySpawnNpc(List.of(busy, free), manager));

        for (int i = 0; i < 20; i++) {
            system.update(0.1f, List.of(busy, free), manager);
        }

        assertEquals(1, system.getActiveNpcs().size());
        assertTrue(busy.hasTask());
        assertTrue(system.getActiveNpcs().get(0).getTargetStation() == free);
    }

    @Test
    void respectsMaxActiveNpcsLimit() {
        NpcSpawnSystem system = new NpcSpawnSystem(0.1f, 1, 2.5f, 50f);
        TaskManager manager = new TaskManager();
        TestStation station = new TestStation(100f, 420f, false);
        List<RoomObject> objects = List.of(station);

        for (int i = 0; i < 10; i++) {
            system.update(0.1f, objects, manager);
            assertTrue(system.getActiveNpcs().size() <= 1);
        }
    }

    private static final class TestStation extends InteractiveObject {
        private TestStation(float x, float y, boolean occupied) {
            super(x, y, "TestStation");
            setSize(40f, 40f);
            if (occupied) {
                assignTask(new DummyTask());
            }
        }

        @Override
        public void update(float delta) {
        }

        @Override
        public void render(SpriteBatch batch) {
        }
    }

    private static final class DummyTask extends sk.fiit.ithelper.task.Task {
        private DummyTask() {
            super("Dummy", 1, 999f);
        }

        @Override
        public void process(Player player, float delta) {
            progress += delta;
        }
    }
}


