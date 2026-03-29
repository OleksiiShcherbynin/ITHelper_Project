package sk.fiit.ithelper.station;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.entity.Player;

public class SparePartsRack extends InteractiveObject {

    public SparePartsRack(float x, float y) {
        super(x, y, "SparePartsRack");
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
