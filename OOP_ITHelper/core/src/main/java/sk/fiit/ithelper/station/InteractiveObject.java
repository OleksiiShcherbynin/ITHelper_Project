
package sk.fiit.ithelper.station;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.task.Task;
import sk.fiit.ithelper.utils.Logger;

public abstract class InteractiveObject extends RoomObject implements Interactable {

    protected String name;
    protected boolean available;
    protected boolean inProgress;
    protected Task curTask;
    protected Texture texture;
    protected float width = 164f;
    protected float height = 164f;


    public InteractiveObject(float x , float y, String name) {
        super(x, y);
        this.name = name;
        this.available = true;
        this.inProgress = false;
    }

    protected void loadTexture(String path) {
        if (Gdx.files == null) {
            return;
        }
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

    public String getStationId() {
        if ("Printer".equals(name)) return "printer";
        if ("ServerRack".equals(name)) return "server";
        if ("WifiStation".equals(name)) return "wifi";
        if ("SparePartsRack".equals(name)) return "spareparts";
        if ("ReceptionDesk".equals(name)) return "reception";
        return name.toLowerCase();
    }

    @Override
    public boolean isAvailable() { return available; }

    @Override
    public String getInteractionHint() {
        if (!available) {
            return "Busy";
        }
        if (curTask == null) {
            return "Press E (No task)";
        }
        return inProgress ? "Press E to stop" : "Press E to work";
    }

    // класть таски
    public void assignTask(Task task) {
        this.curTask = task;
        this.available = true;
        this.inProgress = false;
    }


    public void setAvailable(boolean available) {
        this.available = available;
        if (!available) {
            this.inProgress = false;
        }
    }

    public boolean isInProgress() {
        return inProgress;
    }

    public void startInteraction() {
        if (!available) {
            return;
        }
        inProgress = true;
    }

    public void stopInteraction() {
        inProgress = false;
    }

    public boolean hasTask() {
        return curTask != null;
    }

    public Task getCurrentTask() {
        return curTask;
    }

    public float getTaskProgress() {
        return curTask != null ? curTask.getProgress() : 0f;
    }

    public float getTaskRequiredTime() {
        return curTask != null ? curTask.getTimeRequired() : 1f;
    }

    protected void finishTask() {
        if (curTask != null) {
            Logger.info("InteractiveObject", "Task completed at " + name);
        }
        curTask = null;
        available = true;
        inProgress = false;
    }

    @Override
    public void interact(Player player, float delta) {
        if (curTask == null) {
            return;
        }

        curTask.process(player, delta);
        if (curTask.isCompleted()) {
            finishTask();
        }
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public Rectangle getBounds() {
        return new Rectangle(x - width / 2f, y, width, height);
    }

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
