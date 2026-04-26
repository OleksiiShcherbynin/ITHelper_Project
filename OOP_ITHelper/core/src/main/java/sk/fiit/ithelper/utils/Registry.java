package sk.fiit.ithelper.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Collection;

/**
 * The type Registry.
 *
 * @param <T> the type parameter
 */
public class Registry<T> {
    /**
     * Instantiates a new Registry.
     */
    public Registry() {
    }

    private final Map<String, T> items = new HashMap<>();

    /**
     * Register.
     *
     * @param id   the id
     * @param item the item
     */
    public void register(String id, T item) {
        items.put(id, item);
    }

    /**
     * Get t.
     *
     * @param id the id
     * @return the t
     */
    public T get(String id) {
        return items.get(id);
    }

    /**
     * Gets all.
     *
     * @return the all
     */
    public Collection<T> getAll() {
        return items.values();
    }

    /**
     * Contains boolean.
     *
     * @param id the id
     * @return the boolean
     */
    public boolean contains(String id) {
        return items.containsKey(id);
    }

    /**
     * Clear.
     */
    public void clear() {
        items.clear();
    }
}
