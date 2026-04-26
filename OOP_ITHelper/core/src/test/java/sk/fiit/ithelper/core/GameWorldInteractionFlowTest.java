package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Game world interaction flow test.
 */
class GameWorldInteractionFlowTest {

    /**
     * World creates without errors.
     */
    @Test
    void worldCreatesWithoutErrors() {
        GameWorld world = new GameWorld();
        assertNotNull(world.getPlayer());
        assertNotNull(world.getObjects());
        assertNotNull(world.getNpcs());
    }

    /**
     * Reception desk interaction gives player task.
     */
    @Test
    void receptionDeskInteractionGivesPlayerTask() {
        GameWorld world = new GameWorld();
        world.getPlayer().setPosition(1080f, 150f);

        for (int i = 0; i < 1000; i++) {
            world.update(0.016f, WorldInputState.none());
        }

        world.update(0.016f, new WorldInputState(0f, 0f, true, true));

        assertNotNull(world.getActivePlayerTask());
    }

    /**
     * Full task lifecycle flow.
     */
    @Test
    void fullTaskLifecycleFlow() {
        GameWorld world = new GameWorld();
        world.getPlayer().setPosition(1080f, 150f);
        for (int i = 0; i < 500; i++)
            world.update(0.1f, WorldInputState.none());
        world.update(0.1f, new WorldInputState(0, 0, true, true));
        assertNotNull(world.getActivePlayerTask());

        sk.fiit.ithelper.station.InteractiveObject station = world.getActiveTaskStation();
        assertNotNull(station);
        world.getPlayer().setPosition(station.getX(), station.getY());

        for (int i = 0; i < 300; i++) {
            world.update(0.1f, new WorldInputState(0, 0, true, true));
        }

        assertFalse(station.hasTask());
        assertNotNull(world.getActivePlayerTask());
        assertTrue(world.getActivePlayerTask().isCompleted());

        world.getPlayer().setPosition(1080f, 150f);
        world.update(0.1f, new WorldInputState(0, 0, true, true));

        assertNull(world.getActivePlayerTask());
        assertTrue(world.getPlayer().getScore() > 0);
    }
}
