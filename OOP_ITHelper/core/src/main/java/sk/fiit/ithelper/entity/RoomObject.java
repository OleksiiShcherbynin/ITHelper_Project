package sk.fiit.ithelper.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * The type Room object.
 */
public abstract class RoomObject {

    /**
     * The X.
     */
    protected float x, /**
     * The Y.
     */
    y;

    /**
     * Instantiates a new Room object.
     *
     * @param x the x
     * @param y the y
     */
    public RoomObject(float x, float y) {

        this.x = x;
        this.y = y;
    }

    /**
     * Update.
     *
     * @param delta the delta
     */
    public abstract void update(float delta);

    /**
     * Render.
     *
     * @param batch the batch
     */
    public abstract void render(SpriteBatch batch);

    /**
     * Dispose.
     */
    public void dispose() { }

    /**
     * Gets x.
     *
     * @return the x
     */
    public float getX() { return x; }

    /**
     * Gets y.
     *
     * @return the y
     */
    public float getY() { return y; }
}
