package sk.fiit.ithelper.core;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type More interaction tests.
 */
public class MoreInteractionTests {

    /**
     * Test try interact.
     */
    @Test
    public void testTryInteract() {
        InteractionSystem system = new InteractionSystem(25f);
        Player player = new Player(100, 100);
        TestInteractable station = new TestInteractable(110, 100);

        List<RoomObject> objects = new ArrayList<>();
        objects.add(station);

        boolean result = system.tryInteract(player, objects, true, 0.1f);
        assertTrue(result);
        assertEquals(1, station.calls);
    }

    /**
     * Test try interact no input.
     */
    @Test
    public void testTryInteractNoInput() {
        InteractionSystem system = new InteractionSystem(25f);
        Player player = new Player(100, 100);
        TestInteractable station = new TestInteractable(110, 100);

        List<RoomObject> objects = new ArrayList<>();
        objects.add(station);

        boolean result = system.tryInteract(player, objects, false, 0.1f);
        assertFalse(result);
        assertEquals(0, station.calls);
    }

    /**
     * Test interaction fallback bounds.
     */
    @Test
    public void testInteractionFallbackBounds() {
        InteractionSystem system = new InteractionSystem(50f);
        Player player = new Player(100, 100);
        TestInteractable station = new TestInteractable(150, 100);

        assertTrue(system.isWithinInteractionZone(player, (RoomObject)station));
    }

    private static class TestInteractable extends RoomObject implements Interactable {
        /**
         * The Calls.
         */
        int calls = 0;

        /**
         * Instantiates a new Test interactable.
         *
         * @param x the x
         * @param y the y
         */
        public TestInteractable(float x, float y) { super(x, y); }
        @Override public String getName() { return "test"; }
        @Override public boolean isAvailable() { return true; }
        @Override public void interact(Player p, float d) { calls++; }
        @Override public String getInteractionHint() { return "E"; }
        @Override public void update(float d) {}
        @Override public void render(SpriteBatch b) {}
    }
}
