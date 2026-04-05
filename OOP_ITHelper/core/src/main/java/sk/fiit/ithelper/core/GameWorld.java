package sk.fiit.ithelper.core;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Polygon;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.station.ServerRack;
import sk.fiit.ithelper.station.SparePartsRack;
import sk.fiit.ithelper.station.WifiStation;
import sk.fiit.ithelper.station.Workstation;
import sk.fiit.ithelper.task.TaskManager;

import java.util.ArrayList;
import java.util.List;


public class GameWorld {

    private final GameTimer gameTimer;
    private final TaskManager taskManager;

    private Player player;
    private List<RoomObject> objects; // предметы

    private Polygon roomBounds; // границы комнаты

    private static final float INTERACT_RADIUS = 80f;

    public GameWorld() {
        gameTimer   = new GameTimer();
        taskManager = new TaskManager();
        objects     = new ArrayList<>();

        initPlayer();
        initStations();
        initRoomBounds();
    }

    private void initPlayer() {
        player = new Player(700, 140);
    }

    private void initStations() {
        objects.add(new Workstation(400, 200));
        objects.add(new ServerRack(1100, 200));
        objects.add(new WifiStation(1300, 150));
        objects.add(new SparePartsRack(800, 200));
    }


    private void initRoomBounds() {
        float[] verts = { // граница
            175, 40,
            258, 270,
            1320, 270,
            1410, 40
        };
        roomBounds = new Polygon(verts);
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

        // проверка границ
        if (roomBounds.contains(nx, ny)) {
            player.move(dx, dy);
        }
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
