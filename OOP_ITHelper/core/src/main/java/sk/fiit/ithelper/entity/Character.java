package sk.fiit.ithelper.entity;

public abstract class Character extends RoomObject {

    protected float speed;
    protected String name;

    public Character(float x, float y, float speed, String name) {
        super(x, y);
        this.speed = speed;
        this.name = name;
    }

    public abstract void move(float dx, float dy);

    // оверлоадиг - движение НПС к точке

    public void move(float targetX, float targetY, float delta) {
        float dx = targetX - x;
        float dy = targetY - y;

        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        if (dist < 0.001f) return; // почти на месте

        float step = speed * delta;

        if (step >= dist) {

            x = targetX;
            y = targetY;
        } else {

            x += dx / dist * step;
            y += dy / dist * step;
        }
    }

    public String getName() { return name; }
}
