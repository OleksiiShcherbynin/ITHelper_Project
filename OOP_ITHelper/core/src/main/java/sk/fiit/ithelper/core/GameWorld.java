package sk.fiit.ithelper.core;


import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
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

    private static final float INTERACT_RADIUS = 80f;
    private static final float PLAYER_HITBOX_WIDTH = 28f;
    private static final float PLAYER_HITBOX_HEIGHT = 40f;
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

        if (safeInput.isInteractPressed()) {
            tryInteract();
        }

        movePlayer(delta, safeInput.getMoveX(), safeInput.getMoveY());

        for (RoomObject obj : objects) {
            obj.update(delta);
        }
    }

    private void movePlayer(float delta, float dxInput, float dyInput) {
        if (dxInput == 0 && dyInput == 0) return;
        float len = (float) Math.sqrt(dxInput * dxInput + dyInput * dyInput);
        dxInput /= len;
        dyInput /= len;
        float step = player.getSpeed() * delta;
        float dx = dxInput * step;
        float dy = dyInput * step;

        float nx = player.getX() + dx;
        float ny = player.getY() + dy;

        Rectangle nextPlayer = new Rectangle(nx - PLAYER_HITBOX_WIDTH / 2f, ny, PLAYER_HITBOX_WIDTH, PLAYER_HITBOX_HEIGHT);
        if (canMoveTo(nextPlayer)) {
            player.move(dx, dy);
        }
    }

    private boolean canMoveTo(Rectangle playerBox) {
        if (!isInsideWorld(playerBox)) {
            return false;
        }

        for (Rectangle block : collisionBlocks) {
            if (playerBox.overlaps(block)) {
                return false;
            }
        }

        return true;
    }

    private boolean isInsideWorld(Rectangle playerBox) {
        return isInsideMovementBoundary(playerBox.x, playerBox.y)
            && isInsideMovementBoundary(playerBox.x + playerBox.width, playerBox.y)
            && isInsideMovementBoundary(playerBox.x, playerBox.y + playerBox.height)
            && isInsideMovementBoundary(playerBox.x + playerBox.width, playerBox.y + playerBox.height);
    }

    private boolean isInsideMovementBoundary(float x, float y) {
        return Intersector.isPointInPolygon(movementBoundary, 0, movementBoundary.length, x, y);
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

    private void tryInteract() {
        Interactable target = findNearestInteractable();
        if (target != null) {
            target.interact(player);
            interactionIndicatorVisible = !interactionIndicatorVisible;
        }
    }

    // поиск ближайщего объекта в комнате!
    private Interactable findNearestInteractable() {
        for (RoomObject obj : objects) {
            if (!(obj instanceof Interactable it)) continue;
            if (!it.isAvailable()) continue;

            float dist = (float) Math.hypot(obj.getX() - player.getX(), obj.getY() - player.getY());
            if (dist < INTERACT_RADIUS) return it;
        }
        return null;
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
    public float getPlayerHitboxWidth() { return PLAYER_HITBOX_WIDTH; }
    public float getPlayerHitboxHeight() { return PLAYER_HITBOX_HEIGHT; }
    public float getInteractRadius() { return INTERACT_RADIUS; }
    public boolean isInteractionIndicatorVisible() { return interactionIndicatorVisible; }
}
