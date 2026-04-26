package sk.fiit.ithelper.core;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.entity.Player;

import java.util.List;

/**
 * The type Player movement system.
 */
public class PlayerMovementSystem {
    /**
     * Instantiates a new Player movement system.
     */
    public PlayerMovementSystem() {
    }

    private static final float PLAYER_HITBOX_WIDTH = 28f;
    private static final float PLAYER_HITBOX_HEIGHT = 40f;

    /**
     * Move.
     *
     * @param player          the player
     * @param delta           the delta
     * @param inputState      the input state
     * @param worldBounds     the world bounds
     * @param collisionBlocks the collision blocks
     */
    public void move(
        Player player,
        float delta,
        WorldInputState inputState,
        float[] worldBounds,
        List<Rectangle> collisionBlocks
    ) {
        if (player == null || delta <= 0f || inputState == null) return;

        float dxInput = inputState.getMoveX();
        float dyInput = inputState.getMoveY();
        if (dxInput == 0f && dyInput == 0f) {
            player.setMovementState(0f, 0f, false);
            return;
        }

        float len = (float) Math.sqrt(dxInput * dxInput + dyInput * dyInput);
        dxInput /= len;
        dyInput /= len;

        player.setMovementState(dxInput, dyInput, true);

        float step = player.getSpeed() * delta;
        float dx = dxInput * step;
        float dy = dyInput * step;

        float nx = player.getX() + dx;
        float ny = player.getY() + dy;

        Rectangle nextPlayer = new Rectangle(
            nx - PLAYER_HITBOX_WIDTH / 2f,
            ny,
            PLAYER_HITBOX_WIDTH,
            PLAYER_HITBOX_HEIGHT
        );

        if (canMoveTo(nextPlayer, worldBounds, collisionBlocks)) {
            player.move(dx, dy);
        }
    }

    private boolean canMoveTo(Rectangle playerBox, float[] worldBounds, List<Rectangle> collisionBlocks) {
        if (!isInsideWorld(playerBox, worldBounds)) {
            return false;
        }

        if (collisionBlocks == null || collisionBlocks.isEmpty()) {
            return true;
        }

        for (Rectangle block : collisionBlocks) {
            if (block != null && playerBox.overlaps(block)) {
                return false;
            }
        }

        return true;
    }

    private boolean isInsideWorld(Rectangle playerBox, float[] worldBounds) {
        if (worldBounds == null || worldBounds.length < 6) {
            return false;
        }

        return isInsideWorldBounds(playerBox.x, playerBox.y, worldBounds)
            && isInsideWorldBounds(playerBox.x + playerBox.width, playerBox.y, worldBounds)
            && isInsideWorldBounds(playerBox.x, playerBox.y + playerBox.height, worldBounds)
            && isInsideWorldBounds(playerBox.x + playerBox.width, playerBox.y + playerBox.height, worldBounds);
    }

    private boolean isInsideWorldBounds(float x, float y, float[] worldBounds) {
        return Intersector.isPointInPolygon(worldBounds, 0, worldBounds.length, x, y);
    }

    /**
     * Gets player hitbox width.
     *
     * @return the player hitbox width
     */
    public float getPlayerHitboxWidth() {
        return PLAYER_HITBOX_WIDTH;
    }

    /**
     * Gets player hitbox height.
     *
     * @return the player hitbox height
     */
    public float getPlayerHitboxHeight() {
        return PLAYER_HITBOX_HEIGHT;
    }
}

