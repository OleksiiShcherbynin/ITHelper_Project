package sk.fiit.ithelper.utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UtilsFinalTest {

    @Test
    void testLoggerDoesNotThrow() {
        assertDoesNotThrow(() -> {
            Logger.info("Test", "Info message");
            Logger.debug("Test", "Debug message");
            Logger.error("Test", "Error message");
        });
    }

    @Test
    void testEventBusFull() {
        EventBus bus = new EventBus();
        final boolean[] received = { false };
        bus.subscribe(String.class, s -> received[0] = true);
        bus.publish("Hello");
        assertTrue(received[0]);
        assertDoesNotThrow(() -> bus.publish(123));
    }

    @Test
    void testRegistry() {
        Registry<Integer> registry = new Registry<>();
        registry.register("one", 1);
        assertEquals(1, registry.get("one"));
        assertNotNull(registry.getAll());
        assertTrue(registry.contains("one"));
        assertFalse(registry.contains("two"));
        assertEquals(1, registry.getAll().size());
        registry.clear();
        assertFalse(registry.contains("one"));
    }

    @Test
    void testSaveManagerBasics() {
        SaveManager sm = new SaveManager();
        assertNotNull(sm);
        SaveManager.GameStateData data = new SaveManager.GameStateData();
        data.playerScore = 100;
        assertEquals(100, data.playerScore);
    }
}
