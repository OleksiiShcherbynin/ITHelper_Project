package sk.fiit.ithelper.entity;

/**
 * The type Character.
 */
public abstract class Character extends RoomObject {

    /**
     * The Speed.
     */
    protected float speed;
    /**
     * The Name.
     */
    protected String name;

    /**
     * Instantiates a new Character.
     *
     * @param x     the x
     * @param y     the y
     * @param speed the speed
     * @param name  the name
     */
    public Character(float x, float y, float speed, String name) {
        super(x, y);
        this.speed = speed;
        this.name = name;
    }

    /**
     * Move.
     *
     * @param dx the dx
     * @param dy the dy
     */
    public abstract void move(float dx, float dy);

    // оверлоадиг - движение НПС к точке

    /**
     * Move.
     *
     * @param targetX the target x
     * @param targetY the target y
     * @param delta   the delta
     */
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

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() { return name; }
}
