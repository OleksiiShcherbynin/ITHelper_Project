package sk.fiit.ithelper.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public abstract class RoomObject {

    protected float x, y;

    public RoomObject(float x, float y) {

        this.x = x;
        this.y = y;
    }

    public abstract void update(float delta);

    public abstract void render(SpriteBatch batch);

    public void dispose() { }

    public float getX() { return x; }
    public float getY() { return y; }
}
