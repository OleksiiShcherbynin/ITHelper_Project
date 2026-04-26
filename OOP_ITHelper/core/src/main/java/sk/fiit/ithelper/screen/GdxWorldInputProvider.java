package sk.fiit.ithelper.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import sk.fiit.ithelper.core.WorldInputProvider;
import sk.fiit.ithelper.core.WorldInputState;

/**
 * The type Gdx world input provider.
 */
public class GdxWorldInputProvider implements WorldInputProvider {
    /**
     * Instantiates a new Gdx world input provider.
     */
    public GdxWorldInputProvider() {
    }

    @Override
    public WorldInputState readInput() {
        float moveX = 0f;
        float moveY = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT))  moveX -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) moveX += 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN))  moveY -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP))    moveY += 1f;

        boolean interactPressed = Gdx.input.isKeyPressed(Input.Keys.E);
        boolean interactJustPressed = Gdx.input.isKeyJustPressed(Input.Keys.E);
        return new WorldInputState(moveX, moveY, interactPressed, interactJustPressed);
    }
}

