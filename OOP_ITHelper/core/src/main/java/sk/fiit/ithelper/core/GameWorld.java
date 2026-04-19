package sk.fiit.ithelper.core;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.station.ServerRack;
import sk.fiit.ithelper.station.SparePartsRack;
import sk.fiit.ithelper.station.WifiStation;
import sk.fiit.ithelper.station.Printer;

import java.util.ArrayList;
import java.util.List;


public class GameWorld {

    private final GameTimer gameTimer;

    private Player player;
    private final List<RoomObject> objects; // предметы

    private final Rectangle worldBounds;
    private final List<Rectangle> collisionBlocks;

    private static final float INTERACT_RADIUS = 80f;
    private static final float PLAYER_HITBOX_WIDTH = 28f;
    private static final float PLAYER_HITBOX_HEIGHT = 40f;

    public GameWorld() {
        this(1600f, 533f, new ArrayList<>());
    }

    public GameWorld(float worldWidth, float worldHeight, List<Rectangle> collisionBlocks) {
        gameTimer   = new GameTimer();
        objects     = new ArrayList<>();
        this.collisionBlocks = (collisionBlocks == null) ? new ArrayList<>() : new ArrayList<>(collisionBlocks);
        this.worldBounds = new Rectangle(0f, 0f, worldWidth, worldHeight);

        initPlayer();
        initStations();
    }

    private void initPlayer() {
        player = new Player(700, 140);
    }

    private void initStations() {
        objects.add(new Printer(400, 200));
        objects.add(new ServerRack(1100, 200));
        objects.add(new WifiStation(1300, 150));
        objects.add(new SparePartsRack(800, 200));
    }


    public void update(float delta) {
        gameTimer.update(delta);
        handleInput();
        movePlayer(delta);

        for (RoomObject obj : objects) {
            obj.update(delta);
        }
    }

    private void movePlayer(float delta) {
        float dxInput = 0, dyInput = 0;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT))  dxInput -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) dxInput += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN))  dyInput -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP))    dyInput += 1;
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
        return worldBounds.contains(playerBox.x, playerBox.y)
            && worldBounds.contains(playerBox.x + playerBox.width, playerBox.y)
            && worldBounds.contains(playerBox.x, playerBox.y + playerBox.height)
            && worldBounds.contains(playerBox.x + playerBox.width, playerBox.y + playerBox.height);
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            Interactable target = findNearestInteractable();
            if (target != null) {
                target.interact(player);
            }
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

    public void render(SpriteBatch batch) {
        for (RoomObject obj : objects) {
            obj.render(batch);
        }
        player.render(batch);
    }

    public void renderPlayer(ShapeRenderer sr) {
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(Color.CYAN);
        float w = 28, h = 40;
        sr.rect(player.getX() - w / 2, player.getY(), w, h);
        sr.end();
    }



    public GameTimer getGameTimer() { return gameTimer; }
    public Player getPlayer()       { return player; }
}
