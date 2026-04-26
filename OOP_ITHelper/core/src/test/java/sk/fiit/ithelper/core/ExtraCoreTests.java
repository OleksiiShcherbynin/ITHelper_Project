package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Extra core tests.
 */
public class ExtraCoreTests {

    /**
     * Test world input state.
     */
    @Test
    public void testWorldInputState() {
        WorldInputState state = new WorldInputState(1f, -1f, true, false);
        assertEquals(1f, state.getMoveX());
        assertEquals(-1f, state.getMoveY());
        assertTrue(state.isInteractPressed());
        assertFalse(state.isInteractJustPressed());

        WorldInputState none = WorldInputState.none();
        assertEquals(0f, none.getMoveX());
        assertFalse(none.isInteractPressed());
    }

    /**
     * Test interaction system nulls.
     */
    @Test
    public void testInteractionSystemNulls() {
        InteractionSystem system = new InteractionSystem();
        assertFalse(system.isWithinInteractionZone(null, (sk.fiit.ithelper.entity.RoomObject)null));
        assertNull(system.findNearestInteractable(null, null));
    }

    /**
     * Test game timer reset.
     */
    @Test
    public void testGameTimerReset() {
        GameTimer timer = new GameTimer();
        timer.update(10f);
        timer.reset();
        assertEquals(0, timer.getTotalSeconds());
    }

    @Test
    void testGameConfig() {
        assertTrue(GameConfig.DEFAULT_NPC_SPEED > 0);
        GameConfig config = GameConfig.defaults();
        assertEquals(GameConfig.DEFAULT_NPC_SPEED, config.getNpcSpeed());
    }
}
