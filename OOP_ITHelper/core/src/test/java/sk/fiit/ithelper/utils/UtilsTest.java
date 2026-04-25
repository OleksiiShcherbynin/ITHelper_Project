package sk.fiit.ithelper.utils;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The type Utils test.
 */
public class UtilsTest {

    /**
     * Test registry.
     */
    @Test
    public void testRegistry() {
        Registry<String> registry = new Registry<>();
        registry.register("key1", "value1");

        assertTrue(registry.contains("key1"));
        assertEquals("value1", registry.get("key1"));
        assertFalse(registry.contains("key2"));
        assertEquals(1, registry.getAll().size());

        registry.clear();
        assertFalse(registry.contains("key1"));
        assertEquals(0, registry.getAll().size());
    }

    /**
     * Test event bus.
     */
    @Test
    public void testEventBus() {
        EventBus eventBus = new EventBus();
        AtomicBoolean eventReceived = new AtomicBoolean(false);

        class TestEvent {}

        EventBus.EventListener listener = event -> {
            if (event instanceof TestEvent) {
                eventReceived.set(true);
            }
        };

        eventBus.subscribe(TestEvent.class, listener);
        eventBus.publish(new TestEvent());

        assertTrue(eventReceived.get());

        eventReceived.set(false);
        eventBus.unsubscribe(TestEvent.class, listener);
        eventBus.publish(new TestEvent());
        assertFalse(eventReceived.get());
    }
}
