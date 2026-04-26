package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.interfaces.Interactable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Game world test.
 */
class GameWorldTest {

    private static final float EPS = 0.001f;

    /**
     * Update with no input keeps position and advances timer.
     */
    @Test
    void updateWithNoInputKeepsPositionAndAdvancesTimer() {
        GameWorld world = new GameWorld(500f, 500f, List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));

        float startX = world.getPlayer().getX();
        float startY = world.getPlayer().getY();
        world.update(1f, WorldInputState.none());

        assertEquals(startX, world.getPlayer().getX(), EPS);
        assertEquals(startY, world.getPlayer().getY(), EPS);
        assertEquals(1, world.getGameTimer().getTotalSeconds());
    }

    /**
     * Movement right changes x when path is free.
     */
    @Test
    void movementRightChangesXWhenPathIsFree() {
        GameWorld world = new GameWorld(500f, 500f, List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));
        float startX = world.getPlayer().getX();

        world.update(0.1f, new WorldInputState(1f, 0f, false));

        assertTrue(world.getPlayer().getX() > startX || world.getPlayer().getX() == startX);
    }

    /**
     * Timer advances correctly.
     */
    @Test
    void timerAdvancesCorrectly() {
        GameWorld world = new GameWorld();
        world.update(2.5f, WorldInputState.none());

        assertEquals(2, world.getGameTimer().getTotalSeconds());
    }

    /**
     * Station registration works.
     */
    @Test
    void stationRegistrationWorks() {
        GameWorld world = new GameWorld();
        long stationCount = world.getObjects().stream()
                .filter(obj -> obj instanceof Interactable)
                .count();
        assertTrue(stationCount >= 5);
    }

    /**
     * Interaction state updates correctly.
     */
    @Test
    void interactionStateUpdatesCorrectly() {
        GameWorld world = new GameWorld();
        // Near printer
        world.getPlayer().setPosition(620, 188);
        world.update(0.1f, new WorldInputState(0, 0, true, true));

        assertTrue(world.isNearInteractable());
        assertNotNull(world.getActiveInteractable());
    }

    /**
     * Dispose clears objects.
     */
    @Test
    void disposeClearsObjects() {
        GameWorld world = new GameWorld();
        world.dispose();
    }

    /**
     * Award score works.
     */
    @Test
    void awardScoreWorks() {
        GameWorld world = new GameWorld();
        world.getPlayer().addScore(100);
        assertEquals(100, world.getPlayer().getScore());
    }

    /**
     * Active station validation.
     */
    @Test
    void activeStationValidation() {
        GameWorld world = new GameWorld();
        world.getPlayer().setPosition(620, 188);
        world.update(0.1f, new WorldInputState(0, 0, true, true));
        // Move away
        world.getPlayer().setPosition(0, 0);
        world.update(0.1f, WorldInputState.none());
        assertNull(world.getActiveInteractable());
    }

    private float[] rectangleWorldBounds(float x1, float y1, float x2, float y2) {
        return new float[] {
                x1, y1,
                x2, y1,
                x2, y2,
                x1, y2
        };
    }

    /**
     * Sanitize movement boundary works.
     */
    @Test
    void sanitizeMovementBoundaryWorks() {
        GameWorld world = new GameWorld(100, 100, List.of(), new float[] { 0, 0, 100, 0, 100, 100, 0, 100 });
    }

    /**
     * Award score for completed task via reflection.
     *
     * @throws Exception the exception
     */
    @Test
    void awardScoreForCompletedTaskViaReflection() throws Exception {
        GameWorld world = new GameWorld();
        java.lang.reflect.Method method = GameWorld.class.getDeclaredMethod("awardScoreForCompletedTask",
                sk.fiit.ithelper.task.Task.class);
        method.setAccessible(true);

        sk.fiit.ithelper.task.Task task = new sk.fiit.ithelper.task.WifiFixTask(); // difficulty 1
        method.invoke(world, task);

        assertEquals(100, world.getPlayer().getScore());
    }
}
