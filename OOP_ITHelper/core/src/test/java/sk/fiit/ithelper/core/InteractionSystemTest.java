package sk.fiit.ithelper.core;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The type Interaction system test.
 */
class InteractionSystemTest {

    /**
     * Interaction triggers only within radius.
     */
    @Test
    void interactionTriggersOnlyWithinRadius() {
        InteractionSystem system = new InteractionSystem(80f);
        Player player = new Player(100f, 100f);
        InteractableObject nearStation = new InteractableObject(140f, 100f, true);
        InteractableObject farStation = new InteractableObject(250f, 100f, true);

        boolean nearResult = system.tryInteract(player, List.of(nearStation), true, 0.1f);
        boolean farResult = system.tryInteract(player, List.of(farStation), true, 0.1f);

        assertTrue(nearResult);
        assertEquals(1, nearStation.getInteractCalls());
        assertFalse(farResult);
        assertEquals(0, farStation.getInteractCalls());
    }

    /**
     * Interaction ignores unavailable station.
     */
    @Test
    void interactionIgnoresUnavailableStation() {
        InteractionSystem system = new InteractionSystem(80f);
        Player player = new Player(100f, 100f);
        InteractableObject station = new InteractableObject(130f, 100f, false);

        boolean result = system.tryInteract(player, List.of(station), true, 0.1f);

        assertFalse(result);
        assertEquals(0, station.getInteractCalls());
    }

    /**
     * Interaction not triggered when no interact input.
     */
    @Test
    void interactionNotTriggeredWhenNoInteractInput() {
        InteractionSystem system = new InteractionSystem(80f);
        Player player = new Player(100f, 100f);
        InteractableObject station = new InteractableObject(130f, 100f, true);

        boolean result = system.tryInteract(player, List.of(station), false, 0.1f);

        assertFalse(result);
        assertEquals(0, station.getInteractCalls());
    }

    /**
     * Nearest interactable selected.
     */
    @Test
    void nearestInteractableSelected() {
        InteractionSystem system = new InteractionSystem(80f);
        Player player = new Player(100f, 100f);
        InteractableObject nearest = new InteractableObject(120f, 100f, true);
        InteractableObject second = new InteractableObject(150f, 100f, true);

        Interactable found = system.findNearestInteractable(player, List.of(second, nearest));

        assertNotNull(found);
        assertEquals("Station-120.0", found.getName());
    }

    /**
     * Interaction zone overlap triggers interaction.
     */
    @Test
    void interactionZoneOverlapTriggersInteraction() {
        java.util.Map<String, com.badlogic.gdx.math.Rectangle> zones = new java.util.HashMap<>();
        zones.put("test", new com.badlogic.gdx.math.Rectangle(50, 50, 100, 100));
        InteractionSystem system = new InteractionSystem(25f, zones);

        Player player = new Player(100, 100); // Bounds at 86, 100, 28, 40
        // (100 - 14, 100, 28, 40) overlaps with (50, 50, 100, 100)

        sk.fiit.ithelper.station.InteractiveObject station = new sk.fiit.ithelper.station.InteractiveObject(0, 0, "Test") {
            @Override public void update(float d) {}
            @Override public void render(SpriteBatch b) {}
            @Override public String getStationId() { return "test"; }
        };

        assertTrue(system.isWithinInteractionZone(player, (sk.fiit.ithelper.entity.RoomObject) station));
    }

    /**
     * Nearest interactable returns null for empty or null list.
     */
    @Test
    void nearestInteractableReturnsNullForEmptyOrNullList() {
        InteractionSystem system = new InteractionSystem(80f);
        Player player = new Player(100f, 100f);

        assertNull(system.findNearestInteractable(player, List.of()));
        assertNull(system.findNearestInteractable(player, null));
    }

    private static final class InteractableObject extends RoomObject implements Interactable {
        private final String name;
        private boolean available;
        private int interactCalls;

        private InteractableObject(float x, float y, boolean available) {
            super(x, y);
            this.available = available;
            this.name = "Station-" + x;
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
            return available ? "E" : "busy";
        }

        @Override
        public void update(float delta) {
        }

        @Override
        public void render(SpriteBatch batch) {
        }

        /**
         * Gets interact calls.
         *
         * @return the interact calls
         */
        public int getInteractCalls() {
            return interactCalls;
        }
    }
}

