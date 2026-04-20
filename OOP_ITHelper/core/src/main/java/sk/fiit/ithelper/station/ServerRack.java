package sk.fiit.ithelper.station;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.entity.Player;

public class ServerRack extends InteractiveObject {

    private static final float DEFAULT_WIDTH = 118.667f;
    private static final float DEFAULT_HEIGHT = 151f;

    public ServerRack(float x, float y) {
        this(x, y, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public ServerRack(float x, float y, float width, float height) {
        super(x, y, "ServerRack");
        loadTexture("stations/server.png");
        setSize(width, height);
    }

    @Override
    public void interact(Player player) {
        if (curTask != null) {
            curTask.process(player); // работать
        }
    }


    @Override
    public void update(float delta) {
    }

    @Override
    public void render(SpriteBatch batch) {
        super.render(batch);
    }
}
