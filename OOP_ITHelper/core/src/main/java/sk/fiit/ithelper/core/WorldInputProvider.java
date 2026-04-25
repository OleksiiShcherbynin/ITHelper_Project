package sk.fiit.ithelper.core;

/**
 * The interface World input provider.
 */
public interface WorldInputProvider {
    /**
     * Read input world input state.
     *
     * @return the world input state
     */
    WorldInputState readInput();
}

