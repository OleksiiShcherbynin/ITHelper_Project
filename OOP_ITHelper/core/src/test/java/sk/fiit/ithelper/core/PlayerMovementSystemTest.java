package sk.fiit.ithelper.core;

import com.badlogic.gdx.math.Rectangle;
import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Player;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The type Player movement system test.
 */
class PlayerMovementSystemTest {

    private static final float EPS = 0.001f;

    /**
     * Movement diagonal is normalized.
     */
    @Test
    void movementDiagonalIsNormalized() {
        PlayerMovementSystem system = new PlayerMovementSystem();
        Player player = new Player(100f, 100f);

        float startX = player.getX();
        float startY = player.getY();

        system.move(player, 1f, new WorldInputState(1f, 1f, false), rectangleWorldBounds(0f, 0f, 1000f, 1000f), List.of());

        float dx = player.getX() - startX;
        float dy = player.getY() - startY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        assertEquals(player.getSpeed(), distance, EPS);
    }

    /**
     * Movement blocked by collision block.
     */
    @Test
    void movementBlockedByCollisionBlock() {
        PlayerMovementSystem system = new PlayerMovementSystem();
        Player player = new Player(100f, 60f);

        float startX = player.getX();
        float startY = player.getY();

        Rectangle block = new Rectangle(110f, 60f, 30f, 40f);

        system.move(player, 0.1f, new WorldInputState(1f, 0f, false), rectangleWorldBounds(0f, 0f, 1000f, 1000f), List.of(block));

        assertEquals(startX, player.getX(), EPS);
        assertEquals(startY, player.getY(), EPS);
    }

    /**
     * Movement blocked by world bounds.
     */
    @Test
    void movementBlockedByWorldBounds() {
        PlayerMovementSystem system = new PlayerMovementSystem();
        Player player = new Player(90f, 60f);

        float startX = player.getX();
        float startY = player.getY();

        system.move(player, 0.1f, new WorldInputState(1f, 0f, false), rectangleWorldBounds(0f, 0f, 120f, 120f), List.of());

        assertEquals(startX, player.getX(), EPS);
        assertEquals(startY, player.getY(), EPS);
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

