package sk.fiit.ithelper.core;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameWorldTest {

    private static final float EPS = 0.001f;

    @Test
    void updateWithNoInputKeepsPositionAndAdvancesTimer() {
        Player player = new Player(100f, 100f);
        GameWorld world = createWorld(player, new ArrayList<>(), List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));

        world.update(1f, WorldInputState.none());

        assertEquals(100f, player.getX(), EPS);
        assertEquals(100f, player.getY(), EPS);
        assertEquals(1, world.getGameTimer().getTotalSeconds());
    }

    @Test
    void movementRightChangesXWhenPathIsFree() {
        Player player = new Player(100f, 100f);
        GameWorld world = createWorld(player, new ArrayList<>(), List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));

        world.update(0.1f, new WorldInputState(1f, 0f, false));

        assertTrue(player.getX() > 100f);
        assertEquals(100f, player.getY(), EPS);
    }

    @Test
    void movementIntoCollisionBlockDoesNotChangePosition() {
        Player player = new Player(100f, 60f);
        Rectangle block = new Rectangle(110f, 60f, 30f, 40f);
        GameWorld world = createWorld(player, new ArrayList<>(), List.of(block), rectangleWorldBounds(0f, 0f, 500f, 500f));

        world.update(0.1f, new WorldInputState(1f, 0f, false));

        assertEquals(100f, player.getX(), EPS);
        assertEquals(60f, player.getY(), EPS);
    }

    @Test
    void interactionInputNearStationStartsInteractionOnJustPress() {
        Player player = new Player(100f, 100f);
        TestInteractableObject station = new TestInteractableObject(130f, 100f, true);
        GameWorld world = createWorld(player, List.of(station), List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));

        world.update(0.016f, new WorldInputState(0f, 0f, true, true));

        assertTrue(world.isNearInteractable());
        assertTrue(world.isInteractionIndicatorVisible());
        assertEquals(station, world.getActiveInteractable());
        assertEquals(1, station.getInteractCalls());
    }

    @Test
    void secondJustPressStopsInteraction() {
        Player player = new Player(100f, 100f);
        TestInteractableObject station = new TestInteractableObject(130f, 100f, true);
        GameWorld world = createWorld(player, List.of(station), List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));

        world.update(0.016f, new WorldInputState(0f, 0f, true, true));
        world.update(0.016f, new WorldInputState(0f, 0f, true, true));

        assertNull(world.getActiveInteractable());
        assertEquals(1, station.getInteractCalls());
    }

    @Test
    void leavingInteractionRadiusResetsActiveState() {
        Player player = new Player(100f, 100f);
        TestInteractableObject station = new TestInteractableObject(130f, 100f, true);
        GameWorld world = createWorld(player, List.of(station), List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));

        world.update(0.016f, new WorldInputState(0f, 0f, true, true));
        player.setPosition(400f, 400f);
        world.update(0.016f, WorldInputState.none());

        assertNull(world.getActiveInteractable());
        assertFalse(world.isNearInteractable());
    }

    @Test
    void interactionOutsideRadiusDoesNotActivateIndicator() {
        Player player = new Player(100f, 100f);
        TestInteractableObject farStation = new TestInteractableObject(400f, 400f, true);
        GameWorld world = createWorld(player, List.of(farStation), List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));

        world.update(0.016f, new WorldInputState(0f, 0f, true, true));

        assertFalse(world.isNearInteractable());
        assertFalse(world.isInteractionIndicatorVisible());
        assertEquals(0, farStation.getInteractCalls());
    }

    @Test
    void invalidBoundaryFallsBackToWorldRectangleSafely() {
        Player player = new Player(100f, 100f);
        float[] invalidBoundary = new float[] {0f, 0f, 1f};
        GameWorld world = createWorld(player, List.of(), List.of(), invalidBoundary);

        world.update(0.1f, new WorldInputState(1f, 0f, false));

        assertTrue(player.getX() > 100f);
    }

    private GameWorld createWorld(Player player, List<RoomObject> objects, List<Rectangle> collisionBlocks, float[] boundary) {
        return new GameWorld(500f, 500f, collisionBlocks, boundary, player, objects);
    }

    private float[] rectangleWorldBounds(float x1, float y1, float x2, float y2) {
        return new float[] {
            x1, y1,
            x2, y1,
            x2, y2,
            x1, y2
        };
    }

    private static final class TestInteractableObject extends RoomObject implements Interactable {
        private final String name;
        private final boolean available;
        private int interactCalls;

        private TestInteractableObject(float x, float y, boolean available) {
            super(x, y);
            this.name = "Test-" + x;
            this.available = available;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public boolean isAvailable() {
            return available;
        }

        @Override
        public void interact(Player player, float delta) {
            interactCalls++;
        }

        @Override
        public String getInteractionHint() {
            return "E";
        }

        @Override
        public void update(float delta) {
        }

        @Override
        public void render(SpriteBatch batch) {
        }

        int getInteractCalls() {
            return interactCalls;
        }
    }
}

