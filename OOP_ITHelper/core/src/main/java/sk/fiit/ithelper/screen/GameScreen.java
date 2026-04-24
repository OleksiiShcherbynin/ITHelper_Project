package sk.fiit.ithelper.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapObjects;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import sk.fiit.ithelper.ITHelperGame;
import sk.fiit.ithelper.core.GameWorld;
import sk.fiit.ithelper.core.WorldInputProvider;
import sk.fiit.ithelper.core.WorldInputState;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.station.InteractiveObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GameScreen implements Screen {

    private enum GameState { RUNNING, PAUSED }

    private static final float BASE_VIEWPORT_WIDTH = 800f;
    private static final float BASE_VIEWPORT_HEIGHT = 480f;

    private final ITHelperGame game;
    private GameState gameState = GameState.RUNNING;

    private SpriteBatch batch;
    private Texture playerTexture;
    private TiledMap tiledMap;
    private OrthogonalTiledMapRenderer mapRenderer;
    private BitmapFont font;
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
        font = new BitmapFont();
        worldRenderer = new GameWorldRenderer(batch, font);
        inputProvider = new GdxWorldInputProvider();
        playerTexture = new Texture(Gdx.files.internal("characters/main_char/walk.png"));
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
        Map<String, Rectangle> interactionZones = loadInteractionZones(tiledMap);
        float[] movementBoundaryPoints = createMovementBoundaryPoints();
        gameWorld = new GameWorld(worldWidth, worldHeight, collisions, movementBoundaryPoints, interactionZones);
        gameWorld.getPlayer().setTexture(playerTexture);

        game.setViewport(BASE_VIEWPORT_WIDTH, BASE_VIEWPORT_HEIGHT);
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

    private Map<String, Rectangle> loadInteractionZones(TiledMap map) {
        Map<String, Rectangle> zones = new java.util.HashMap<>();
        if (map.getLayers().get("interactions") == null) {
            return zones;
        }

        MapObjects objects = map.getLayers().get("interactions").getObjects();
        for (MapObject object : objects) {
            if (object instanceof RectangleMapObject rectObject) {
                String stationId = rectObject.getProperties().get("stationId", String.class);
                if (stationId != null) {
                    Rectangle rect = rectObject.getRectangle();
                    zones.put(stationId, new Rectangle(rect.x, rect.y, rect.width, rect.height));
                }
            }
        }
        return zones;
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

        updateCameraToPlayer(delta);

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

        mapRenderer.setView(camera);
        mapRenderer.render();

        worldRenderer.render(gameWorld, camera);

        batch.begin();
        float hudX = camera.position.x - camera.viewportWidth / 2f;
        float hudRight = camera.position.x + camera.viewportWidth / 2f;
        float hudTop = camera.position.y + camera.viewportHeight / 2f;

        String timeStr = "Time: " + gameWorld.getGameTimer().toString();
        font.draw(batch, timeStr, hudX + 20, hudTop - 20);
        font.draw(batch, "Score: " + gameWorld.getPlayer().getScore(), hudX + 20, hudTop - 45);

        if (gameState == GameState.PAUSED) {
            font.draw(batch, "PAUSED (P)", camera.position.x - 60, hudTop - 20);
        }

        sk.fiit.ithelper.task.Task playerTask = gameWorld.getActivePlayerTask();
        if (playerTask != null) {
            String taskText = "Task: " + playerTask.getName();
            String stationText = "Go to: " + playerTask.getTargetStationName();
            font.draw(batch, taskText, hudRight - 200, hudTop - 20);
            font.draw(batch, stationText, hudRight - 200, hudTop - 45);

            if (playerTask.isCompleted()) {
                font.draw(batch, "DONE! Return to ReceptionDesk", hudRight - 250, hudTop - 70);
            } else {
                float prog = playerTask.getProgress();
                float req = playerTask.getTimeRequired();
                int percent = (int) Math.min(100, (prog / req) * 100);
                font.draw(batch, "Progress: " + percent + "%", hudRight - 200, hudTop - 70);
            }
        }

        Interactable nearest = gameWorld.getCurrentInteractable();
        Interactable active = gameWorld.getActiveInteractable();

        if (active != null) {
            font.draw(batch, "Active: " + active.getName(), hudX + 20, hudTop - 70);
        }

        if (nearest != null) {
            font.draw(batch, "[E] Interact - " + nearest.getName(), camera.position.x - 95, camera.position.y + 100);

            if (nearest instanceof InteractiveObject station) {
                if (active == station && station.hasTask()) {
                    float prog = station.getTaskProgress();
                    float req = station.getTaskRequiredTime();
                    int percent = (int) Math.min(100, (prog / req) * 100);
                    font.draw(batch, "Progress: " + percent + "%", camera.position.x - 40, camera.position.y + 80);
                }
            }
        }

        batch.end();


    }

    /** Smoothly lerp the camera toward the player instead of snapping. */
    private static final float CAMERA_LERP_SPEED = 5f;

    private void updateCameraToPlayer(float delta) {
        OrthographicCamera camera = game.getCamera();
        float px = gameWorld.getPlayer().getX();
        float py = gameWorld.getPlayer().getY();

        float halfW = camera.viewportWidth / 2f;
        float halfH = camera.viewportHeight / 2f;

        float targetX;
        float targetY;

        if (camera.viewportWidth >= worldWidth) {
            targetX = worldWidth / 2f;
        } else {
            targetX = Math.max(halfW, Math.min(px, worldWidth - halfW));
        }

        if (camera.viewportHeight >= worldHeight) {
            targetY = worldHeight / 2f;
        } else {
            targetY = Math.max(halfH, Math.min(py, worldHeight - halfH));
        }

        float lerp = Math.min(1f, CAMERA_LERP_SPEED * delta);
        float newX = camera.position.x + (targetX - camera.position.x) * lerp;
        float newY = camera.position.y + (targetY - camera.position.y) * lerp;

        camera.position.set(newX, newY, 0f);
        camera.update();
    }


    @Override
    public void resize(int width, int height) {
        if (worldWidth <= 0 || worldHeight <= 0 || width == 0 || height == 0) {
            return;
        }

        OrthographicCamera camera = game.getCamera();
        float baseAspect = BASE_VIEWPORT_WIDTH / BASE_VIEWPORT_HEIGHT;
        float windowAspect = (float) width / (float) height;

        float viewportWidth;
        float viewportHeight;

        if (windowAspect > baseAspect) {
            viewportHeight = BASE_VIEWPORT_HEIGHT;
            viewportWidth = BASE_VIEWPORT_HEIGHT * windowAspect;
        } else {
            viewportWidth = BASE_VIEWPORT_WIDTH;
            viewportHeight = BASE_VIEWPORT_WIDTH / windowAspect;
        }

        if (viewportWidth > worldWidth) viewportWidth = worldWidth;
        if (viewportHeight > worldHeight) viewportHeight = worldHeight;

        camera.setToOrtho(false, viewportWidth, viewportHeight);
        updateCameraToPlayer(1f);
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
        if (worldRenderer != null) {
            worldRenderer.dispose();
        }
        font.dispose();
        if (playerTexture != null) {
            playerTexture.dispose();
        }
        if (mapRenderer != null) {
            mapRenderer.dispose();
        }
        if (tiledMap != null) {
            tiledMap.dispose();
        }
    }
}

