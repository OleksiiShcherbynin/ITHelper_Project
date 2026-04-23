package sk.fiit.ithelper.screen;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.core.GameWorld;
import sk.fiit.ithelper.entity.Npc;
import sk.fiit.ithelper.entity.RoomObject;

public class GameWorldRenderer {

    private final SpriteBatch batch;

    public GameWorldRenderer(SpriteBatch batch) {
        this.batch = batch;
    }

    public void render(GameWorld gameWorld, OrthographicCamera camera) {
        if (gameWorld == null || camera == null) {
            return;
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (RoomObject obj : gameWorld.getObjects()) {
            obj.render(batch);
        }
        for (Npc npc : gameWorld.getNpcs()) {
            npc.render(batch);
        }
        gameWorld.getPlayer().render(batch);
        batch.end();
    }

}

