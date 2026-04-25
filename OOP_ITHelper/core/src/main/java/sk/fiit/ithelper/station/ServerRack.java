package sk.fiit.ithelper.station;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.entity.Player;

/**
 * The type Server rack.
 */
public class ServerRack extends InteractiveObject {

    private static final float DEFAULT_WIDTH = 118.667f;
    private static final float DEFAULT_HEIGHT = 151f;

    /**
     * Instantiates a new Server rack.
     *
     * @param x the x
     * @param y the y
     */
    public ServerRack(float x, float y) {
        this(x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * Instantiates a new Server rack.
     *
     * @param x      the x
     * @param y      the y
     * @param width  the width
     * @param height the height
     */
    public ServerRack(float x, float y, float width, float height) {
        super(x, y, "ServerRack");
        loadTexture("stations/server.png");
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
