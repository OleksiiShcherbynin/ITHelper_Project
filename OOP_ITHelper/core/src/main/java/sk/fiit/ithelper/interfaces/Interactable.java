package sk.fiit.ithelper.interfaces;

import sk.fiit.ithelper.entity.Player;

/**
 * The interface Interactable.
 */
public interface Interactable {

    /**
     * Gets name.
     *
     * @return the name
     */
    String getName();

    /**
     * Is available boolean.
     *
     * @return the boolean
     */
    boolean isAvailable();

    /**
     * Interact.
     *
     * @param player the player
     * @param delta  the delta
     */
    void interact(Player player, float delta);

    /**
     * Gets interaction hint.
     *
     * @return the interaction hint
     */
    String getInteractionHint();
}
