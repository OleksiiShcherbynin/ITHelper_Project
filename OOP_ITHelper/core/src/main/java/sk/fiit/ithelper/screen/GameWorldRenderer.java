package sk.fiit.ithelper.screen;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import sk.fiit.ithelper.core.GameWorld;
import sk.fiit.ithelper.entity.RoomObject;

public class GameWorldRenderer {

    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private boolean debugHitboxEnabled = true;

    public GameWorldRenderer(SpriteBatch batch, ShapeRenderer shapeRenderer) {
        this.batch = batch;
        this.shapeRenderer = shapeRenderer;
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
        gameWorld.getPlayer().render(batch);
        batch.end();

        if (!debugHitboxEnabled) {
            return;
        }

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 1f, 1f, 1f);

        float hitboxW = gameWorld.getPlayerHitboxWidth();
        float hitboxH = gameWorld.getPlayerHitboxHeight();
        float hitboxX = gameWorld.getPlayer().getX() - hitboxW / 2f;
        float hitboxY = gameWorld.getPlayer().getY();
        shapeRenderer.rect(hitboxX, hitboxY, hitboxW, hitboxH);

        shapeRenderer.end();
    }

    public void setDebugHitboxEnabled(boolean enabled) {
        this.debugHitboxEnabled = enabled;
    }
}

