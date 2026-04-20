
package sk.fiit.ithelper.station;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.task.Task;

public abstract class InteractiveObject extends RoomObject implements Interactable {

    protected String name;
    protected boolean available;
    protected Task curTask;
    protected Texture texture;
    protected float width = 164f;
    protected float height = 164f;


    public InteractiveObject(float x , float y, String name) {
        super(x, y);
        this.name = name;
        this.available = true;
    }

    protected void loadTexture(String path) {
        if (Gdx.files.internal(path).exists()) {
            texture = new Texture(Gdx.files.internal(path));
        }
    }

    protected void setSize(float width, float height) {
        if (width > 0f) {
            this.width = width;
        }
        if (height > 0f) {
            this.height = height;
        }
    }

    @Override
    public String getName() { return name; }

    @Override
    public boolean isAvailable() { return available; }

    @Override
    public String getInteractionHint() { return available ? "Press E to work" : "Busy";
    }

    // класть таски
    public void assignTask(Task task) {

        this.curTask = task;
        this.available = false;
    }


    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public void render(SpriteBatch batch) {
        if (texture != null) {
            batch.draw(texture, x - width / 2f, y, width, height);
        }
    }

    @Override
    public void dispose() {
        if (texture != null) {
            texture.dispose();
            texture = null;
        }
    }
}
