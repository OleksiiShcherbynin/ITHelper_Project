package sk.fiit.ithelper.core;

import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.station.ServerRack;
import sk.fiit.ithelper.station.SparePartsRack;
import sk.fiit.ithelper.station.WifiStation;
import sk.fiit.ithelper.station.Printer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class GameWorld {

    private final GameTimer gameTimer;

    private Player player;
    private final List<RoomObject> objects; // предметы

    private final List<Rectangle> collisionBlocks;
    private final PlayerMovementSystem movementSystem;
    private final InteractionSystem interactionSystem;

    private boolean interactionIndicatorVisible;
    private final float[] movementBoundary;

    public GameWorld() {
        this(1600f, 533f, new ArrayList<>(), null);
    }

    public GameWorld(float worldWidth, float worldHeight, List<Rectangle> collisionBlocks) {
        this(worldWidth, worldHeight, collisionBlocks, null);
    }

    public GameWorld(float worldWidth, float worldHeight, List<Rectangle> collisionBlocks, float[] movementBoundary) {
        gameTimer   = new GameTimer();
        objects     = new ArrayList<>();
        this.collisionBlocks = (collisionBlocks == null) ? new ArrayList<>() : new ArrayList<>(collisionBlocks);
        this.movementSystem = new PlayerMovementSystem();
        this.interactionSystem = new InteractionSystem();
        this.interactionIndicatorVisible = false;
        this.movementBoundary = sanitizeMovementBoundary(movementBoundary, worldWidth, worldHeight);

        initPlayer();
        initStations();
    }

    private void initPlayer() {
        player = new Player(700, 140);
    }

    private void initStations() {
        objects.add(new Printer(620, 188, 206.333f, 170f));
        objects.add(new ServerRack(425, 160, 170.667f, 250f));
        objects.add(new WifiStation(1383, 72, 240.6667f, 196f));
        objects.add(new SparePartsRack(230, 71, 202.333f, 204.667f));
    }


    public void update(float delta) {
        update(delta, WorldInputState.none());
    }

    public void update(float delta, WorldInputState inputState) {
        gameTimer.update(delta);
        WorldInputState safeInput = (inputState == null) ? WorldInputState.none() : inputState;

        if (interactionSystem.tryInteract(player, objects, safeInput.isInteractPressed())) {
            interactionIndicatorVisible = !interactionIndicatorVisible;
        }

        movementSystem.move(player, delta, safeInput, movementBoundary, collisionBlocks);

        for (RoomObject obj : objects) {
            obj.update(delta);
        }
    }

    private float[] sanitizeMovementBoundary(float[] inputBoundary, float worldWidth, float worldHeight) {
        if (inputBoundary != null && inputBoundary.length == 8) {
            return inputBoundary;
        }

        return new float[] {
            0f, 0f,
            worldWidth, 0f,
            worldWidth, worldHeight,
            0f, worldHeight
        };
    }

    public void dispose() {
        for (RoomObject obj : objects) {
            obj.dispose();
        }
    }

    @Deprecated
    public void render(com.badlogic.gdx.graphics.g2d.SpriteBatch ignoredBatch) {
    }

    @Deprecated
    public void renderPlayer(com.badlogic.gdx.graphics.glutils.ShapeRenderer ignoredRenderer) {
    }



    public GameTimer getGameTimer() { return gameTimer; }
    public Player getPlayer()       { return player; }
    public List<RoomObject> getObjects() { return Collections.unmodifiableList(objects); }
    public float getPlayerHitboxWidth() { return movementSystem.getPlayerHitboxWidth(); }
    public float getPlayerHitboxHeight() { return movementSystem.getPlayerHitboxHeight(); }
    public float getInteractRadius() { return interactionSystem.getInteractRadius(); }
    public boolean isInteractionIndicatorVisible() { return interactionIndicatorVisible; }
}
