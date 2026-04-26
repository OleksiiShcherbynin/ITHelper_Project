
package sk.fiit.ithelper.station;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.exceptions.InvalidStationStateException;
import sk.fiit.ithelper.task.Task;
import sk.fiit.ithelper.utils.EventBus;
import sk.fiit.ithelper.utils.Logger;

/**
 * The type Interactive object.
 */
public abstract class InteractiveObject extends RoomObject implements Interactable {

    /**
     * The type Task completed event.
     */
    public static class TaskCompletedEvent {
        /**
         * The Station.
         */
        public final InteractiveObject station;
        /**
         * The Task.
         */
        public final Task task;

        /**
         * Instantiates a new Task completed event.
         *
         * @param station the station
         * @param task    the task
         */
        public TaskCompletedEvent(InteractiveObject station, Task task) {
            this.station = station;
            this.task = task;
        }
    }

    /**
     * The Name.
     */
    protected String name;
    /**
     * The State.
     */
    protected StationState state;
    /**
     * The In progress.
     */
    protected boolean inProgress;
    /**
     * The Cur task.
     */
    protected Task curTask;
    /**
     * The Texture.
     */
    protected Texture texture;
    /**
     * The Outlined texture.
     */
    protected Texture outlinedTexture;
    /**
     * Is highlighted.
     */
    protected boolean highlighted = false;
    /**
     * The Width.
     */
    protected float width = 164f;
    /**
     * The Height.
     */
    protected float height = 164f;
    /**
     * The Event bus.
     */
    protected EventBus eventBus;

    /**
     * Instantiates a new Interactive object.
     *
     * @param x    the x
     * @param y    the y
     * @param name the name
     */
    public InteractiveObject(float x, float y, String name) {
        super(x, y);
        this.name = name;
        this.state = StationState.AVAILABLE;
        this.inProgress = false;
    }

    /**
     * Sets event bus.
     *
     * @param eventBus the event bus
     */
    public void setEventBus(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    /**
     * Load texture.
     *
     * @param path the path
     */
    protected void loadTexture(String path) {
        if (Gdx.files == null) {
            return;
        }
        if (Gdx.files.internal(path).exists()) {
            texture = new Texture(Gdx.files.internal(path));
        }

        String outlinedPath = path.replace(".png", "_outlined.png");
        if (Gdx.files.internal(outlinedPath).exists()) {
            outlinedTexture = new Texture(Gdx.files.internal(outlinedPath));
        }
    }

    /**
     * Sets size.
     *
     * @param width  the width
     * @param height the height
     */
    protected void setSize(float width, float height) {
        if (width > 0f) {
            this.width = width;
        }
        if (height > 0f) {
            this.height = height;
        }
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * Gets station id.
     *
     * @return the station id
     */
    public String getStationId() {
        if ("Printer".equals(name))
            return "printer";
        if ("ServerRack".equals(name))
            return "server";
        if ("WifiStation".equals(name))
            return "wifi";
        if ("SparePartsRack".equals(name))
            return "spareparts";
        if ("ReceptionDesk".equals(name))
            return "reception";
        return name.toLowerCase();
    }

    @Override
    public boolean isAvailable() {
        return state == StationState.AVAILABLE;
    }

    @Override
    public String getInteractionHint() {
        if (state != StationState.AVAILABLE && state != StationState.BUSY) {
            return state.name();
        }
        if (curTask == null) {
            return "Press E (No task)";
        }
        return inProgress ? "Press E to stop" : "Press E to work";
    }

    /**
     * Assign task.
     *
     * @param task the task
     */
    // класть таски
    public void assignTask(Task task) {
        if (state != StationState.AVAILABLE && state != StationState.COOLDOWN) {
            throw new InvalidStationStateException("Cannot assign task to station in state: " + state);
        }
        this.curTask = task;
        this.state = StationState.BUSY;
        this.inProgress = false;
        this.cooldownTimer = 0f;
    }

    private float cooldownTimer = 0f;
    private static final float COOLDOWN_DURATION = 5f;

    @Override
    public void update(float delta) {
        if (state == StationState.COOLDOWN) {
            cooldownTimer -= delta;
            if (cooldownTimer <= 0) {
                state = StationState.AVAILABLE;
                Logger.info("InteractiveObject", name + " is now AVAILABLE again.");
            }
        }
    }

    /**
     * Sets available.
     *
     * @param available the available
     */
    public void setAvailable(boolean available) {
        this.state = available ? StationState.AVAILABLE : StationState.BUSY;
        if (!available) {
            this.inProgress = false;
        }
    }

    /**
     * Sets state.
     *
     * @param state the state
     */
    public void setState(StationState state) {
        this.state = state;
    }

    /**
     * Gets state.
     *
     * @return the state
     */
    public StationState getState() {
        return state;
    }

    /**
     * Is in progress boolean.
     *
     * @return the boolean
     */
    public boolean isInProgress() {
        return inProgress;
    }

    /**
     * Start interaction.
     */
    public void startInteraction() {
        if (state != StationState.BUSY && state != StationState.AVAILABLE) {
            return;
        }
        inProgress = true;
    }

    /**
     * Stop interaction.
     */
    public void stopInteraction() {
        inProgress = false;
    }

    /**
     * Has task boolean.
     *
     * @return the boolean
     */
    public boolean hasTask() {
        return curTask != null;
    }

    /**
     * Gets current task.
     *
     * @return the current task
     */
    public Task getCurrentTask() {
        return curTask;
    }

    /**
     * Gets task progress.
     *
     * @return the task progress
     */
    public float getTaskProgress() {
        return curTask != null ? curTask.getProgress() : 0f;
    }

    /**
     * Gets task required time.
     *
     * @return the task required time
     */
    public float getTaskRequiredTime() {
        return curTask != null ? curTask.getTimeRequired() : 1f;
    }

    /**
     * Finish task.
     */
    protected void finishTask() {
        if (curTask != null) {
            Logger.info("InteractiveObject", "Task completed at " + name);
            if (eventBus != null) {
                eventBus.publish(new TaskCompletedEvent(this, curTask));
            }
        }
        curTask = null;
        state = StationState.COOLDOWN;
        cooldownTimer = COOLDOWN_DURATION;
        inProgress = false;
        highlighted = false;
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

    /**
     * Gets width.
     *
     * @return the width
     */
    public float getWidth() {
        return width;
    }

    /**
     * Gets height.
     *
     * @return the height
     */
    public float getHeight() {
        return height;
    }

    /**
     * Gets bounds.
     *
     * @return the bounds
     */
    public Rectangle getBounds() {
        return new Rectangle(x - width / 2f, y, width, height);
    }

    @Override
    public void render(SpriteBatch batch) {
        Texture textureToDraw = (highlighted && outlinedTexture != null) ? outlinedTexture : texture;
        if (textureToDraw != null) {
            batch.draw(textureToDraw, x - width / 2f, y, width, height);
        }
    }

    /**
     * Sets highlighted.
     *
     * @param highlighted the highlighted
     */
    public void setHighlighted(boolean highlighted) {
        this.highlighted = highlighted;
    }

    @Override
    public void dispose() {
        if (texture != null) {
            texture.dispose();
            texture = null;
        }
        if (outlinedTexture != null) {
            outlinedTexture.dispose();
            outlinedTexture = null;
        }
    }
}
