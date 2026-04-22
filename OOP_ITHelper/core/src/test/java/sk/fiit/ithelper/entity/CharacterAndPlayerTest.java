package sk.fiit.ithelper.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CharacterAndPlayerTest {

    private static final float EPS = 0.001f;

    @Test
    void characterMoveTowardsTargetReachesPointWhenStepIsBigEnough() {
        DummyCharacter character = new DummyCharacter(0f, 0f, 10f, "Dummy");

        character.move(3f, 4f, 1f);

        assertEquals(3f, character.getX(), EPS);
        assertEquals(4f, character.getY(), EPS);
    }

    @Test
    void characterMoveTowardsTargetMovesPartiallyWhenStepIsSmall() {
        DummyCharacter character = new DummyCharacter(0f, 0f, 1f, "Dummy");

        character.move(3f, 4f, 1f);

        assertEquals(0.6f, character.getX(), EPS);
        assertEquals(0.8f, character.getY(), EPS);
    }

    @Test
    void playerPositionAndBasicMoveWork() {
        Player player = new Player(10f, 20f);

        player.move(5f, -2f);
        player.setPosition(100f, 200f);

        assertEquals(100f, player.getX(), EPS);
        assertEquals(200f, player.getY(), EPS);
        assertEquals(28f, player.getBounds().width, EPS);
        assertTrue(player.getSpeed() > 0f);
    }

    @Test
    void playerTargetMoveCurrentlyDoesNothing() {
        Player player = new Player(10f, 20f);

        player.move(50f, 70f, 0.5f);

        assertEquals(10f, player.getX(), EPS);
        assertEquals(20f, player.getY(), EPS);
    }

    @Test
    void playerFacingUpdatesFromMovementState() {
        Player player = new Player(10f, 20f);

        player.setMovementState(1f, 0f, true);

        assertEquals(Player.Facing.BACK, player.getFacing());
        assertTrue(player.isMoving());

        player.setMovementState(0f, 0f, false);

        assertEquals(Player.Facing.BACK, player.getFacing());
        assertFalse(player.isMoving());
    }

    private static final class DummyCharacter extends Character {

        private DummyCharacter(float x, float y, float speed, String name) {
            super(x, y, speed, name);
        }

        @Override
        public void move(float dx, float dy) {
            x += dx;
            y += dy;
        }

        @Override
        public void update(float delta) {
        }

        @Override
        public void render(SpriteBatch batch) {
        }
    }
}

