package sk.fiit.ithelper.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import sk.fiit.ithelper.ITHelperGame;
import sk.fiit.ithelper.core.GameWorld;

public class GameScreen implements Screen {

    private enum GameState { RUNNING, PAUSED }

    private final ITHelperGame game;
    private GameState gameState = GameState.RUNNING;

    private SpriteBatch batch;
    private Texture roomTexture;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private GameWorld gameWorld;

    public GameScreen(ITHelperGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = game.getBatch();
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();
        roomTexture = new Texture(Gdx.files.internal("office.jpg"));
        gameWorld = new GameWorld();

        float texWidth = roomTexture.getWidth();
        float texHeight = roomTexture.getHeight();
        game.setViewport(texWidth, texHeight);
    }

    @Override
    public void render(float delta) {
        handleInput();

        if (gameState == GameState.RUNNING) {
            gameWorld.update(delta);
        }

        draw();
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            gameState = (gameState == GameState.RUNNING) ? GameState.PAUSED : GameState.RUNNING;
        }
    }

    private void draw() {
        ScreenUtils.clear(0, 0, 0, 1);

        OrthographicCamera camera = game.getCamera();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        batch.begin();
        batch.draw(roomTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        String timeStr = "Time: " + gameWorld.getGameTimer().toString();
        font.draw(batch, timeStr, 20, Gdx.graphics.getHeight() - 20);

        if (gameState == GameState.PAUSED) {
            float cx = Gdx.graphics.getWidth() / 2f - 60;
            font.draw(batch, "PAUSED (P)", cx, Gdx.graphics.getHeight() - 20);
        }

        gameWorld.render(batch);
        batch.end();

        gameWorld.renderPlayer(shapeRenderer);
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        font.dispose();
        roomTexture.dispose();
    }
}

