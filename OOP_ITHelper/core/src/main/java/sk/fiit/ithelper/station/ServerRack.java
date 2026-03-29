package sk.fiit.ithelper.station;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.entity.Player;

public class ServerRack extends InteractiveObject {

    public ServerRack(float x, float y) {
        super(x, y, "ServerRack");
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
    }
}
