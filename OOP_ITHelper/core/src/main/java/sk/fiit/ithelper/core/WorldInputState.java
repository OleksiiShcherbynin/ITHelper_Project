package sk.fiit.ithelper.core;

/**
 * The type World input state.
 */
public final class WorldInputState {

    private static final WorldInputState NONE = new WorldInputState(0f, 0f, false, false);

    private final float moveX;
    private final float moveY;
    private final boolean interactPressed;
    private final boolean interactJustPressed;

    /**
     * Instantiates a new World input state.
     *
     * @param moveX           the move x
     * @param moveY           the move y
     * @param interactPressed the interact pressed
     */
    public WorldInputState(float moveX, float moveY, boolean interactPressed) {
        this(moveX, moveY, interactPressed, false);
    }

    /**
     * Instantiates a new World input state.
     *
     * @param moveX               the move x
     * @param moveY               the move y
     * @param interactPressed     the interact pressed
     * @param interactJustPressed the interact just pressed
     */
    public WorldInputState(float moveX, float moveY, boolean interactPressed, boolean interactJustPressed) {
        this.moveX = moveX;
        this.moveY = moveY;
        this.interactPressed = interactPressed;
        this.interactJustPressed = interactJustPressed;
    }

    /**
     * None world input state.
     *
     * @return the world input state
     */
    public static WorldInputState none() {
        return NONE;
    }

    /**
     * Gets move x.
     *
     * @return the move x
     */
    public float getMoveX() {
        return moveX;
    }

    /**
     * Gets move y.
     *
     * @return the move y
     */
    public float getMoveY() {
        return moveY;
    }

    /**
     * Is interact pressed boolean.
     *
     * @return the boolean
     */
    public boolean isInteractPressed() {
        return interactPressed;
    }

    /**
     * Is interact just pressed boolean.
     *
     * @return the boolean
     */
    public boolean isInteractJustPressed() {
        return interactJustPressed;
    }
}

