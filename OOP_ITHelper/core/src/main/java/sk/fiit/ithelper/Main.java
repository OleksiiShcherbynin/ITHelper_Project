package sk.fiit.ithelper;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.utils.ScreenUtils;

public class Main extends ApplicationAdapter {

    private enum GameState {
        RUNNING,
        PAUSED
    }

    private GameState gameState = GameState.RUNNING;

    private ShapeRenderer shapeRenderer;

    private float playerX, playerY;
    private float playerSpeed = 200f;
    private float playerRadius = 10f;

    private SpriteBatch batch;
    private Texture roomTexture;
    private Polygon roomPolygon;
    private BitmapFont font;

    private float gameTimeAccum = 0f;
    private int   gameSeconds   = 0;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();

        playerX = 700;
        playerY = 140;

        batch = new SpriteBatch();
        roomTexture = new Texture(Gdx.files.internal("office.jpg"));
        font = new BitmapFont();

        float[] verts = new float[] {
            175,  40,
            258, 270,
            1320, 270,
            1410,  40
        };
        roomPolygon = new Polygon(verts);

        Gdx.app.log("DEBUG", "player in polygon = " + roomPolygon.contains(playerX, playerY));
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        handleInput();

        if (gameState == GameState.RUNNING) {
            update(delta);
        }

        draw();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        roomTexture.dispose();
        font.dispose();
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {   // срабатывает один раз при нажатии[web:325]
            if (gameState == GameState.RUNNING) {
                gameState = GameState.PAUSED;
            } else {
                gameState = GameState.RUNNING;
            }
        }
    }

    private void update(float delta) {
        gameTimeAccum += delta;
        while (gameTimeAccum >= 1f) {
            gameTimeAccum -= 1f;
            gameSeconds++;
        }

        float step = playerSpeed * delta;

        float newX = playerX;
        float newY = playerY;

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            newX -= step;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            newX += step;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            newY -= step;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            newY += step;
        }

        if (roomPolygon.contains(newX, newY)) {
            playerX = newX;
            playerY = newY;
        }
    }

    private void draw() {
        ScreenUtils.clear(0, 0, 0, 1);

        batch.begin();
        batch.draw(roomTexture, 0, 0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight());

        String timerText = "Time: " + gameSeconds + " s";
        font.draw(batch, timerText, 20, Gdx.graphics.getHeight() - 20);

        if (gameState == GameState.PAUSED) {
            String pauseText = "PAUSED (P)";
            font.draw(batch, pauseText,
                Gdx.graphics.getWidth() / 2f - 60,
                Gdx.graphics.getHeight() - 20);
        }

        batch.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(1, 1, 1, 1);
        shapeRenderer.circle(playerX, playerY, playerRadius);

        shapeRenderer.setColor(1, 0, 0, 1);
        float[] v = roomPolygon.getVertices();
        for (int i = 0; i < v.length; i += 2) {
            shapeRenderer.circle(v[i], v[i + 1], 5);
        }

        shapeRenderer.end();
    }
}
