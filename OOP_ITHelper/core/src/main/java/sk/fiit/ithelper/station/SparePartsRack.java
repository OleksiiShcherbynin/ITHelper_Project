package sk.fiit.ithelper.station;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.entity.Player;

/**
 * The type Spare parts rack.
 */
public class SparePartsRack extends InteractiveObject {

    private static final float DEFAULT_WIDTH = 122.333f;
    private static final float DEFAULT_HEIGHT = 104.667f;

    /**
     * Instantiates a new Spare parts rack.
     *
     * @param x the x
     * @param y the y
     */
    public SparePartsRack(float x, float y) {
        this(x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * Instantiates a new Spare parts rack.
     *
     * @param x      the x
     * @param y      the y
     * @param width  the width
     * @param height the height
     */
    public SparePartsRack(float x, float y, float width, float height) {
        super(x, y, "SparePartsRack");
        loadTexture("stations/spareparts.png");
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
