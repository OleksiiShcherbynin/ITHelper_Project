package sk.fiit.ithelper;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * The type It helper game.
 */
public class ITHelperGame extends Game {
    /**
     * Instantiates a new It helper game.
     */
    public ITHelperGame() {
    }

    private SpriteBatch batch;
    private OrthographicCamera camera;

    @Override
    public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.update();

        setScreen(new sk.fiit.ithelper.screen.MenuScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
        if (batch != null) {
            batch.dispose();
        }
    }

    /**
     * Gets batch.
     *
     * @return the batch
     */
    public SpriteBatch getBatch() {
        return batch;
    }

    /**
     * Gets camera.
     *
     * @return the camera
     */
    public OrthographicCamera getCamera() {
        return camera;
    }

    /**
     * Sets viewport.
     *
     * @param width  the width
     * @param height the height
     */
    public void setViewport(float width, float height) {
        camera.setToOrtho(false, width, height);
        camera.update();
    }
}

