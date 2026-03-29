package sk.fiit.ithelper.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Npc extends Character {

    public Npc(float x, float y, String name) {
        super(x, y, 100f, name);
    }

    @Override
    public void move(float dx, float dy) {
        x += dx;
        y += dy;
    }

    @Override
    public void move(float targetX, float targetY, float delta) {
        // потом
    }

    @Override
    public void update(float delta) { }

    @Override
    public void render(SpriteBatch batch) { }
}
