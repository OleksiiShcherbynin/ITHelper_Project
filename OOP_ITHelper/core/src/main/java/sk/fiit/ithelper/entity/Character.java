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
    public abstract void move(float targetX, float targetY, float delta);

    public String getName() { return name; }
}
