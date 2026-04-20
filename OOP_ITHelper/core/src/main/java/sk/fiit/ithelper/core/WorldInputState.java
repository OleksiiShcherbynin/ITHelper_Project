package sk.fiit.ithelper.core;

public final class WorldInputState {

    private static final WorldInputState NONE = new WorldInputState(0f, 0f, false);

    private final float moveX;
    private final float moveY;
    private final boolean interactPressed;

    public WorldInputState(float moveX, float moveY, boolean interactPressed) {
        this.moveX = moveX;
        this.moveY = moveY;
        this.interactPressed = interactPressed;
    }

    public static WorldInputState none() {
        return NONE;
    }

    public float getMoveX() {
        return moveX;
    }

    public float getMoveY() {
        return moveY;
    }

    public boolean isInteractPressed() {
        return interactPressed;
    }
}

