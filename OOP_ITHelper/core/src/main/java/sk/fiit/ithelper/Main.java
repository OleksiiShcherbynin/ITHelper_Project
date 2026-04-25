package sk.fiit.ithelper;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import sk.fiit.ithelper.core.GameWorld;
import sk.fiit.ithelper.entity.RoomObject;

/**
 * The type Main.
 */
public class Main extends ApplicationAdapter {

    private enum GameState {
        /**
         * Running game state.
         */
        RUNNING,
        /**
         * Paused game state.
         */
        PAUSED }
    private GameState gameState = GameState.RUNNING;

    private SpriteBatch batch;
    private Texture roomTexture;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer; // пока пустой

    private GameWorld gameWorld;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();
        roomTexture = new Texture(Gdx.files.internal("office.jpg"));
        gameWorld = new GameWorld();
    }

    @Override
    public void render() {
        float dt = Gdx.graphics.getDeltaTime();

        handleInput();
        if (gameState == GameState.RUNNING) {
            gameWorld.update(dt);
        }
        draw();
    }

    private void handleInput() {
        // пауза по P
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            gameState = (gameState == GameState.RUNNING) ? GameState.PAUSED : GameState.RUNNING;
        }
    }

    private void draw() {
        ScreenUtils.clear(0, 0, 0, 1);

        batch.begin();
        batch.draw(roomTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        String timeStr = "Time: " + gameWorld.getGameTimer().toString();
        font.draw(batch, timeStr, 20, Gdx.graphics.getHeight() - 20);

        if (gameState == GameState.PAUSED) {
            float cx = Gdx.graphics.getWidth() / 2f - 60;
            font.draw(batch, "PAUSED (P)", cx, Gdx.graphics.getHeight() - 20);
        }

        for (RoomObject obj : gameWorld.getObjects()) {
            obj.render(batch);
        }
        gameWorld.getPlayer().render(batch);
        batch.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0f, 1f, 1f, 1f);
        float w = gameWorld.getPlayerHitboxWidth();
        float h = gameWorld.getPlayerHitboxHeight();
        shapeRenderer.rect(gameWorld.getPlayer().getX() - w / 2f, gameWorld.getPlayer().getY(), w, h);
        shapeRenderer.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
        roomTexture.dispose();
    }
}
