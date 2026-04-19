package sk.fiit.ithelper.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import sk.fiit.ithelper.ITHelperGame;
import sk.fiit.ithelper.core.GameWorld;

import java.util.ArrayList;
import java.util.List;

public class GameScreen implements Screen {

    private enum GameState { RUNNING, PAUSED }

    private final ITHelperGame game;
    private GameState gameState = GameState.RUNNING;

    private SpriteBatch batch;
    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer mapRenderer;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private GameWorld gameWorld;
    private float worldWidth;
    private float worldHeight;

    public GameScreen(ITHelperGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = game.getBatch();
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();
        tiledMap = new TmxMapLoader().load("maps/office_level.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(tiledMap);

        MapProperties props = tiledMap.getProperties();
        int mapTilesWide = props.get("width", Integer.class);
        int mapTilesHigh = props.get("height", Integer.class);
        int tileWidth = props.get("tilewidth", Integer.class);
        int tileHeight = props.get("tileheight", Integer.class);
        worldWidth = mapTilesWide * tileWidth;
        worldHeight = mapTilesHigh * tileHeight;

        List<Rectangle> collisions = loadCollisionBlocks(tiledMap);
        gameWorld = new GameWorld(worldWidth, worldHeight, collisions);

        game.setViewport(worldWidth, worldHeight);
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private List<Rectangle> loadCollisionBlocks(TiledMap map) {
        List<Rectangle> blocks = new ArrayList<>();
        if (map.getLayers().get("collisions") == null) {
            return blocks;
        }

        MapObjects objects = map.getLayers().get("collisions").getObjects();

        for (MapObject object : objects) {
            if (object instanceof RectangleMapObject rectObject) {
                Rectangle rect = rectObject.getRectangle();
                blocks.add(new Rectangle(rect.x, rect.y, rect.width, rect.height));
            }
        }

        return blocks;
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
        camera.update();

        mapRenderer.setView(camera);
        mapRenderer.render();

        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        batch.begin();
        float hudX = camera.position.x - camera.viewportWidth / 2f;
        float hudTop = camera.position.y + camera.viewportHeight / 2f;

        String timeStr = "Time: " + gameWorld.getGameTimer().toString();
        font.draw(batch, timeStr, hudX + 20, hudTop - 20);

        if (gameState == GameState.PAUSED) {
            font.draw(batch, "PAUSED (P)", camera.position.x - 60, hudTop - 20);
        }

        gameWorld.render(batch);
        batch.end();

        gameWorld.renderPlayer(shapeRenderer);
    }

    @Override
    public void resize(int width, int height) {
        if (worldWidth <= 0 || worldHeight <= 0 || height == 0) {
            return;
        }

        OrthographicCamera camera = game.getCamera();
        float worldAspect = worldWidth / worldHeight;
        float windowAspect = (float) width / (float) height;

        float viewportWidth = worldWidth;
        float viewportHeight = worldHeight;

        if (windowAspect > worldAspect) {
            viewportWidth = worldHeight * windowAspect;
        } else {
            viewportHeight = worldWidth / windowAspect;
        }

        camera.setToOrtho(false, viewportWidth, viewportHeight);
        camera.position.set(worldWidth / 2f, worldHeight / 2f, 0f);
        camera.update();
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
        if (mapRenderer != null) {
            mapRenderer.dispose();
        }
        if (tiledMap != null) {
            tiledMap.dispose();
        }
    }
}

