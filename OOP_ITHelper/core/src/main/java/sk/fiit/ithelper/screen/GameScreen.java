package sk.fiit.ithelper.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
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
import sk.fiit.ithelper.utils.SaveManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The type Game screen.
 */
public class GameScreen implements Screen {

    private enum GameState {
        /**
         * Running game state.
         */
        RUNNING,
        /**
         * Paused game state.
         */
        PAUSED,
        /**
         * Shop game state.
         */
        SHOP
    }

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
    private SaveManager.GameStateData initialData;
    private float worldWidth;
    private float worldHeight;
    private UpgradeShopOverlay shopOverlay;

    /**
     * Instantiates a new Game screen.
     *
     * @param game the game
     */
    public GameScreen(ITHelperGame game) {
        this.game = game;
    }

    /**
     * Instantiates a new Game screen.
     *
     * @param game the game
     * @param data the data
     */
    public GameScreen(ITHelperGame game, SaveManager.GameStateData data) {
        this.game = game;
        this.initialData = data;
    }

    /**
     * Instantiates a new Game screen.
     *
     * @param game  the game
     * @param world the world
     */
    public GameScreen(ITHelperGame game, GameWorld world) {
        this.game = game;
        this.gameWorld = world;
    }

    @Override
    public void show() {
        batch = game.getBatch();
        font = new BitmapFont();
        font.setColor(Color.YELLOW);
        worldRenderer = new GameWorldRenderer(batch, font);
        inputProvider = new GdxWorldInputProvider();
        playerTexture = new Texture(Gdx.files.internal("characters/main_char/walk.png"));
        tiledMap = new TmxMapLoader().load("maps/office_level.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(tiledMap);

        if (gameWorld == null) {
            MapProperties props = tiledMap.getProperties();
            worldWidth = props.get("width", Integer.class) * props.get("tilewidth", Integer.class);
            worldHeight = props.get("height", Integer.class) * props.get("tileheight", Integer.class);

            List<Rectangle> collisions = loadCollisionBlocks(tiledMap);
            Map<String, Rectangle> interactionZones = loadInteractionZones(tiledMap);
            float[] movementBoundaryPoints = createMovementBoundaryPoints();
            gameWorld = new GameWorld(worldWidth, worldHeight, collisions, movementBoundaryPoints, interactionZones);

            if (initialData != null) {
                gameWorld.getLevelManager().setCurrentDay(initialData.currentDay);
                gameWorld.getLevelManager().setTotalScore(initialData.playerScore);
                gameWorld.getPlayer().addScore(initialData.playerScore);
                gameWorld.getGameTimer().reset(initialData.elapsedSeconds);
                gameWorld.getLevelManager().setUpgrades(initialData.timeBonus, initialData.speedBonus);
            }
        } else {
            worldWidth = gameWorld.getObjects().stream().filter(o -> o instanceof InteractiveObject).findFirst()
                    .map(o -> 1600f).orElse(1600f);
            worldHeight = 533f;
        }

        if (shopOverlay == null) {
            shopOverlay = new UpgradeShopOverlay(gameWorld.getLevelManager(), () -> {
                gameState = GameState.RUNNING;
                Gdx.input.setInputProcessor(null);
            });
        }

        gameWorld.getPlayer().setTexture(playerTexture);
        game.setViewport(BASE_VIEWPORT_WIDTH, BASE_VIEWPORT_HEIGHT);
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private List<Rectangle> loadCollisionBlocks(TiledMap map) {
        List<Rectangle> blocks = new ArrayList<>();
        if (map.getLayers().get("collisions") == null)
            return blocks;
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
        if (map.getLayers().get("interactions") == null)
            return zones;
        MapObjects objects = map.getLayers().get("interactions").getObjects();
        for (MapObject object : objects) {
            if (object instanceof RectangleMapObject rectObject) {
                String stationId = rectObject.getProperties().get("stationId", String.class);
                if (stationId != null) {
                    zones.put(stationId, rectObject.getRectangle());
                }
            }
        }
        return zones;
    }

    private float[] createMovementBoundaryPoints() {
        return new float[] { 175f, 40f, 260, 300, 1330, 300, 1420f, 40 };
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
            if (gameState == GameState.SHOP) {
                gameState = GameState.RUNNING;
                Gdx.input.setInputProcessor(null);
            } else {
                gameState = GameState.SHOP;
                shopOverlay.updateLabels();
                Gdx.input.setInputProcessor(shopOverlay.getStage());
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            if (gameState == GameState.RUNNING) {
                gameState = GameState.PAUSED;
            } else if (gameState == GameState.PAUSED) {
                gameState = GameState.RUNNING;
            }
        }

        WorldInputState inputState = (gameState == GameState.RUNNING) ? inputProvider.readInput()
                : WorldInputState.none();
        float updateDelta = (gameState == GameState.RUNNING) ? delta : 0f;
        gameWorld.update(updateDelta, inputState);

        if (gameWorld.getLevelManager().isDayComplete()) {
            gameWorld.getLevelManager().addElapsedTime(gameWorld.getGameTimer().getTotalSeconds());
            if (gameWorld.getLevelManager().getCurrentDay() == 5 && !gameWorld.getLevelManager().isInfiniteMode()) {
                game.setScreen(new VictoryScreen(game, gameWorld));
            } else {
                game.setScreen(new DaySuccessScreen(game, gameWorld));
            }
            return;
        }

        float limit = 180f + gameWorld.getLevelManager().getTimeBonus();
        if (gameWorld.getGameTimer().getTotalSeconds() >= limit) {
            game.setScreen(new GameOverScreen(game, gameWorld.getPlayer().getScore()));
            dispose();
            return;
        }

        updateCameraToPlayer(delta);
        draw();

        if (gameState == GameState.SHOP) {
            shopOverlay.render(delta);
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
        float hudBottom = camera.position.y - camera.viewportHeight / 2f;

        font.draw(batch, "Time: " + gameWorld.getGameTimer().toString(), hudX + 20, hudTop - 20);
        font.draw(batch, "Total Score: " + gameWorld.getPlayer().getScore(), hudX + 20, hudTop - 45);

        font.draw(batch, "DAY: " + gameWorld.getLevelManager().getCurrentDay(), hudX + 20, hudBottom + 60);
        font.draw(batch, "GOAL: " + gameWorld.getLevelManager().getDayScore() + " / "
                + gameWorld.getLevelManager().getPointsTarget(), hudX + 20, hudBottom + 40);
        int totalLimit = 180 + (int) gameWorld.getLevelManager().getTimeBonus();
        int mins = totalLimit / 60;
        int secs = totalLimit % 60;
        font.draw(batch, String.format("LIMIT: %d:%02d", mins, secs), hudX + 20, hudBottom + 20);

        if (gameState == GameState.PAUSED) {
            font.draw(batch, "PAUSED (P)", camera.position.x - 60, hudTop - 20);
        }

        sk.fiit.ithelper.task.Task playerTask = gameWorld.getActivePlayerTask();
        if (playerTask != null) {
            font.draw(batch, "TASK: " + playerTask.getName(), hudRight - 220, hudTop - 20);
            font.draw(batch, "STATION: " + playerTask.getTargetStationName(), hudRight - 220, hudTop - 45);
            if (playerTask.isCompleted()) {
                font.draw(batch, "DONE! Return to Reception", hudRight - 220, hudTop - 70);
            } else {
                int percent = (int) Math.min(100, (playerTask.getProgress() / playerTask.getTimeRequired()) * 100);
                font.draw(batch, "PROG: " + percent + "%", hudRight - 220, hudTop - 70);
            }
        }

        Interactable nearest = gameWorld.getCurrentInteractable();
        Interactable active = gameWorld.getActiveInteractable();
        if (nearest != null) {
            font.draw(batch, "[E] " + nearest.getName(), camera.position.x - 60, camera.position.y + 110);
            if (nearest instanceof InteractiveObject station && active == station && station.hasTask()) {
                int percent = (int) Math.min(100, (station.getTaskProgress() / station.getTaskRequiredTime()) * 100);
                font.draw(batch, "WORKING: " + percent + "%", camera.position.x - 60, camera.position.y + 90);
            }
        }

        batch.end();
    }

    private void updateCameraToPlayer(float delta) {
        OrthographicCamera camera = game.getCamera();
        float targetX = Math.max(camera.viewportWidth / 2f,
                Math.min(gameWorld.getPlayer().getX(), 1600f - camera.viewportWidth / 2f));
        float targetY = Math.max(camera.viewportHeight / 2f,
                Math.min(gameWorld.getPlayer().getY(), 533f - camera.viewportHeight / 2f));
        float lerp = Math.min(1f, 5f * delta);
        camera.position.x += (targetX - camera.position.x) * lerp;
        camera.position.y += (targetY - camera.position.y) * lerp;
        camera.update();
    }

    @Override
    public void resize(int w, int h) {
        game.getCamera().setToOrtho(false, BASE_VIEWPORT_WIDTH, BASE_VIEWPORT_HEIGHT);
        if (shopOverlay != null)
            shopOverlay.updateViewport(w, h);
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
        if (gameWorld != null)
            gameWorld.dispose();
        if (worldRenderer != null)
            worldRenderer.dispose();
        if (shopOverlay != null)
            shopOverlay.dispose();
        font.dispose();
        if (playerTexture != null)
            playerTexture.dispose();
        if (mapRenderer != null)
            mapRenderer.dispose();
        if (tiledMap != null)
            tiledMap.dispose();
    }
}
