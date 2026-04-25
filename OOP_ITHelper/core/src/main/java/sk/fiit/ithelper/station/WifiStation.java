
package sk.fiit.ithelper.station;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.entity.Player;

/**
 * The type Wifi station.
 */
public class WifiStation extends InteractiveObject {

    private static final float DEFAULT_WIDTH = 91.6667f;
    private static final float DEFAULT_HEIGHT = 96f;

    /**
     * Instantiates a new Wifi station.
     *
     * @param x the x
     * @param y the y
     */
    public WifiStation(float x, float y) {
        this(x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * Instantiates a new Wifi station.
     *
     * @param x      the x
     * @param y      the y
     * @param width  the width
     * @param height the height
     */
    public WifiStation(float x, float y, float width, float height) {
        super(x, y, "WifiStation");
        loadTexture("stations/wifi.png");
        setSize(width, height);
    }

    @Override
    public void interact(Player player, float delta) {
        super.interact(player, delta);
    }


    @Override
    public void update(float delta) { }

    @Override
    public void render(SpriteBatch batch) {
        super.render(batch);
    }
}
