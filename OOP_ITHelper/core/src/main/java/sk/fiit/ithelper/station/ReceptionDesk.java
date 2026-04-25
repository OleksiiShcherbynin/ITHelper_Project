package sk.fiit.ithelper.station;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.entity.Player;

/**
 * The type Reception desk.
 */
public class ReceptionDesk extends InteractiveObject {

    private static final float DEFAULT_WIDTH = 180f;
    private static final float DEFAULT_HEIGHT = 150f;

    /**
     * Instantiates a new Reception desk.
     *
     * @param x the x
     * @param y the y
     */
    public ReceptionDesk(float x, float y) {
        this(x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * Instantiates a new Reception desk.
     *
     * @param x      the x
     * @param y      the y
     * @param width  the width
     * @param height the height
     */
    public ReceptionDesk(float x, float y, float width, float height) {
        super(x, y, "ReceptionDesk");
        loadTexture("stations_original/reception_desk.png");
        setSize(width, height);
    }

    @Override
    public void interact(Player player, float delta) {
        super.interact(player, delta);
    }

    @Override
    public void update(float delta) {
    }

    @Override
    public void render(SpriteBatch batch) {
        super.render(batch);
    }
}

