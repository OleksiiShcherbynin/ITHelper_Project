
package sk.fiit.ithelper.station;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.entity.Player;

public class WifiStation extends InteractiveObject {

    public WifiStation(float x, float y) {
        super(x, y, "WifiStation");
    }

    @Override
    public void interact(Player player) {
        if (curTask != null)
            curTask.process(player); // работать
    }


    @Override
    public void update(float delta) { }

    @Override
    public void render(SpriteBatch batch) { }
}
