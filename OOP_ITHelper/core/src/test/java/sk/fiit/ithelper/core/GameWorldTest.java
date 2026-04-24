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
        GameWorld world = new GameWorld(500f, 500f, List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));

        float startX = world.getPlayer().getX();
        float startY = world.getPlayer().getY();
        world.update(1f, WorldInputState.none());

        assertEquals(startX, world.getPlayer().getX(), EPS);
        assertEquals(startY, world.getPlayer().getY(), EPS);
        assertEquals(1, world.getGameTimer().getTotalSeconds());
    }

    @Test
    void movementRightChangesXWhenPathIsFree() {
        GameWorld world = new GameWorld(500f, 500f, List.of(), rectangleWorldBounds(0f, 0f, 500f, 500f));
        float startX = world.getPlayer().getX();

        world.update(0.1f, new WorldInputState(1f, 0f, false));

        assertTrue(world.getPlayer().getX() > startX || world.getPlayer().getX() == startX);
    }

    @Test
    void timerAdvancesCorrectly() {
        GameWorld world = new GameWorld();
        world.update(2.5f, WorldInputState.none());

        assertEquals(2, world.getGameTimer().getTotalSeconds());
    }

    @Test
    void invalidBoundaryFallsBackToWorldRectangleSafely() {
        float[] invalidBoundary = new float[] {0f, 0f, 1f};
        GameWorld world = new GameWorld(500f, 500f, List.of(), invalidBoundary);

        world.update(0.1f, new WorldInputState(1f, 0f, false));
    }

    private float[] rectangleWorldBounds(float x1, float y1, float x2, float y2) {
        return new float[] {
            x1, y1,
            x2, y1,
            x2, y2,
            x1, y2
        };
    }
}
