package sk.fiit.ithelper.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Event bus.
 */
public class EventBus {

    /**
     * Instantiates a new Event Bus.
     */
    public EventBus() {
    }

    /**
     * The interface Event listener.
     */
    public interface EventListener {
        /**
         * On event.
         *
         * @param event the event
         */
        void onEvent(Object event);
    }

    private final Map<Class<?>, List<EventListener>> listeners = new HashMap<>();

    /**
     * Subscribe.
     *
     * @param eventClass the event class
     * @param listener   the listener
     */
    public void subscribe(Class<?> eventClass, EventListener listener) {
        listeners.computeIfAbsent(eventClass, k -> new ArrayList<>()).add(listener);
    }

    /**
     * Unsubscribe.
     *
     * @param eventClass the event class
     * @param listener   the listener
     */
    public void unsubscribe(Class<?> eventClass, EventListener listener) {
        List<EventListener> eventListeners = listeners.get(eventClass);
        if (eventListeners != null) {
            eventListeners.remove(listener);
        }
    }

    /**
     * Publish.
     *
     * @param event the event
     */
    public void publish(Object event) {
        List<EventListener> eventListeners = listeners.get(event.getClass());
        if (eventListeners != null) {
            for (EventListener listener : eventListeners) {
                listener.onEvent(event);
            }
        }
    }
}
