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
import sk.fiit.ithelper.core.WorldInputProvider;
import sk.fiit.ithelper.core.WorldInputState;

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
    private GameWorldRenderer worldRenderer;
    private WorldInputProvider inputProvider;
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
        worldRenderer = new GameWorldRenderer(batch, shapeRenderer);
        inputProvider = new GdxWorldInputProvider();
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
        float[] movementBoundaryPoints = createMovementBoundaryPoints();
        gameWorld = new GameWorld(worldWidth, worldHeight, collisions, movementBoundaryPoints);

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

    private float[] createMovementBoundaryPoints() {
        return new float[] {
            175f, 40f,
            260, 300,
            1330, 300,
            1420f, 40
        };
    }

    @Override
    public void render(float delta) {
        handlePauseInput();

        WorldInputState inputState = inputProvider.readInput();
        if (gameState != GameState.RUNNING) {
            inputState = WorldInputState.none();
        }

        float updateDelta = (gameState == GameState.RUNNING) ? delta : 0f;
        gameWorld.update(updateDelta, inputState);

        draw();
    }

    private void handlePauseInput() {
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

        worldRenderer.render(gameWorld, camera);

        batch.begin();
        float hudX = camera.position.x - camera.viewportWidth / 2f;
        float hudTop = camera.position.y + camera.viewportHeight / 2f;

        String timeStr = "Time: " + gameWorld.getGameTimer().toString();
        font.draw(batch, timeStr, hudX + 20, hudTop - 20);

        if (gameState == GameState.PAUSED) {
            font.draw(batch, "PAUSED (P)", camera.position.x - 60, hudTop - 20);
        }
        batch.end();


        drawInteractionIndicator(camera);
    }

    private void drawInteractionIndicator(OrthographicCamera camera) {
        if (!gameWorld.isInteractionIndicatorVisible()) {
            return;
        }

        float indicatorX = camera.position.x - camera.viewportWidth / 2f + 24f;
        float indicatorY = camera.position.y;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1f, 0f, 0f, 1f);
        shapeRenderer.circle(indicatorX, indicatorY, 10f);
        shapeRenderer.end();
    }

    @Override
    public void resize(int width, int height) {
        if (worldWidth <= 0 || worldHeight <= 0 || height == 0) {
            return;
        }

        OrthographicCamera camera = game.getCamera();
        float worldAspect = worldWidth / worldHeight;
        float windowAspect = (float) width / (float) height;

        // Keep viewport inside the map so camera never shows outside the room.
        float viewportWidth;
        float viewportHeight;

        if (windowAspect > worldAspect) {
            viewportHeight = worldHeight;
            viewportWidth = worldHeight * windowAspect;
            if (viewportWidth > worldWidth) {
                viewportWidth = worldWidth;
            }
        } else {
            viewportWidth = worldWidth;
            viewportHeight = worldWidth / windowAspect;
            if (viewportHeight > worldHeight) {
                viewportHeight = worldHeight;
            }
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
        if (gameWorld != null) {
            gameWorld.dispose();
        }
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

