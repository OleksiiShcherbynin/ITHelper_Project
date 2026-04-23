package sk.fiit.ithelper.core;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.station.InteractiveObject;
import sk.fiit.ithelper.task.Task;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameWorldInteractionFlowTest {

    private static final float EPS = 0.0001f;

    @Test
    void noTaskCannotProgressEvenWhenInteractionIsActive() {
        Player player = new Player(100f, 100f);
        TestStation station = new TestStation(130f, 100f);
        GameWorld world = createWorld(player, List.of(station));

        world.update(0.1f, new WorldInputState(0f, 0f, true, true));
        world.update(0.2f, new WorldInputState(0f, 0f, true, false));

        assertTrue(station.isInProgress());
        assertFalse(station.hasTask());
        assertEquals(0, player.getScore());
    }

    @Test
    void taskProgressIncreasesOnlyWhileHoldingInteract() {
        Player player = new Player(100f, 100f);
        TestStation station = new TestStation(130f, 100f);
        station.assignTask(new TimedTask("Mini", 1, 5f));
        GameWorld world = createWorld(player, List.of(station));

        world.update(0.1f, new WorldInputState(0f, 0f, true, true));
        world.update(0.4f, new WorldInputState(0f, 0f, true, false));
        float progressAfterHold = station.getTaskProgress();

        world.update(0.4f, new WorldInputState(0f, 0f, false, false));

        assertTrue(progressAfterHold > 0f);
        assertEquals(progressAfterHold, station.getTaskProgress(), EPS);
    }

    @Test
    void completedTaskResetsStationAndAwardsScore() {
        Player player = new Player(100f, 100f);
        TestStation station = new TestStation(130f, 100f);
        station.assignTask(new TimedTask("Fast", 2, 0.2f));
        GameWorld world = createWorld(player, List.of(station));

        world.update(0.1f, new WorldInputState(0f, 0f, true, true));
        world.update(0.2f, new WorldInputState(0f, 0f, true, false));

        assertFalse(station.hasTask());
        assertFalse(station.isInProgress());
        assertNull(world.getActiveInteractable());
        assertEquals(200, player.getScore());
    }

    @Test
    void autoAssignGivesTaskToFreeStation() {
        Player player = new Player(100f, 100f);
        TestStation station = new TestStation(130f, 100f);
        GameWorld world = createWorld(player, List.of(station), true);

        world.update(0.1f, WorldInputState.none());

        assertTrue(station.hasTask());
    }

    private GameWorld createWorld(Player player, List<RoomObject> objects) {
        return createWorld(player, objects, false);
    }

    private GameWorld createWorld(Player player, List<RoomObject> objects, boolean autoAssignTasks) {
        return new GameWorld(500f, 500f, List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f), player, objects, autoAssignTasks);
    }

    private float[] rectangleWorldBounds(float x1, float y1, float x2, float y2) {
        return new float[] {
            x1, y1,
            x2, y1,
            x2, y2,
            x1, y2
        };
    }

    private static final class TestStation extends InteractiveObject {

        private TestStation(float x, float y) {
            super(x, y, "TestStation");
            setSize(32f, 32f);
        }

        @Override
        public void update(float delta) {
        }

        @Override
        public void render(SpriteBatch batch) {
        }
    }

    private static final class TimedTask extends Task {

        private TimedTask(String name, int difficulty, float required) {
            super(name, difficulty, required);
        }

        @Override
        public void process(Player player, float delta) {
            progress += delta;
        }
    }
}

