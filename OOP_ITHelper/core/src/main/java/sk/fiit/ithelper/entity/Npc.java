package sk.fiit.ithelper.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.station.InteractiveObject;
import sk.fiit.ithelper.task.Task;

/**
 * The type Npc.
 */
public class Npc extends Character {

    private static final float HITBOX_WIDTH = 28f;
    private static final float HITBOX_HEIGHT = 40f;
    private static final float RENDER_WIDTH = 88f;
    private static final float RENDER_HEIGHT = 96f;
    private static final float WAYPOINT_REACH_DISTANCE = 14f;
    private static final float WALK_FRAME_DURATION = 0.12f;
    private static final int WALK_FRAMES = 8;
    private static final int WALK_START_COLUMN = 1;
    private static final int SHEET_ROWS = 4;
    private static final int SHEET_COLUMNS = 13;
    private static final float SLIDE_SPEED = 80f;

    private NpcState state;
    private NpcSkin skin;
    private InteractiveObject targetStation;
    private Task assignedTask;
    private final Rectangle bounds;

    private float[] pathToStation;
    private float[] pathToExit;
    private int currentWaypointIndex;
    private float waitTimer;
    private boolean taskDelivered;

    private float animationTime;
    private Player.Facing facing = Player.Facing.FRONT;
    private boolean moving;
    private float waitTimeout = 60f;

    private float queueTargetX = Float.NaN;
    private float queueTargetY = Float.NaN;
    private float departTimer;

    /**
     * Instantiates a new Npc.
     *
     * @param x    the x
     * @param y    the y
     * @param name the name
     */
    public Npc(float x, float y, String name) {
        this(x, y, name, NpcSkin.STUDENT);
    }

    /**
     * Instantiates a new Npc.
     *
     * @param x    the x
     * @param y    the y
     * @param name the name
     * @param skin the skin
     */
    public Npc(float x, float y, String name, NpcSkin skin) {
        super(x, y, 150f, name);
        this.skin = (skin != null) ? skin : NpcSkin.STUDENT;
        this.state = NpcState.SPAWNED;
        this.bounds = new Rectangle(x - HITBOX_WIDTH / 2f, y, HITBOX_WIDTH, HITBOX_HEIGHT);
        this.currentWaypointIndex = 0;
        this.waitTimer = 0f;
        this.taskDelivered = false;
        this.animationTime = 0f;
    }

    /**
     * Sets paths.
     *
     * @param toStation the to station
     * @param toExit    the to exit
     */
    public void setPaths(float[] toStation, float[] toExit) {
        this.pathToStation = toStation;
        this.pathToExit = toExit;
        this.currentWaypointIndex = 0;
    }

    /**
     * Sets target station.
     *
     * @param station the station
     */
    public void setTargetStation(InteractiveObject station) {
        this.targetStation = station;
    }

    /**
     * Sets assigned task.
     *
     * @param task the task
     */
    public void setAssignedTask(Task task) {
        this.assignedTask = task;
    }

    /**
     * Sets speed.
     *
     * @param speed the speed
     */
    public void setSpeed(float speed) {
        if (speed > 0f) {
            this.speed = speed;
        }
    }

    /**
     * Sets wait timeout.
     *
     * @param waitTimeout the wait timeout
     */
    public void setWaitTimeout(float waitTimeout) {
        if (waitTimeout > 0f) {
            this.waitTimeout = waitTimeout;
        }
    }

    /**
     * Clear assigned task.
     */
    public void clearAssignedTask() {
        this.assignedTask = null;
    }

    /**
     * Begin leaving.
     */
    public void beginLeaving() {
        this.state = NpcState.LEAVING;
        this.currentWaypointIndex = 0;
        this.waitTimer = 0f;
        this.moving = true;
    }

    /**
     * Begin departing happy.
     */
    public void beginDepartingHappy() {
        this.state = NpcState.DEPARTING_HAPPY;
        this.departTimer = 0f;
        this.moving = false;
    }

    /**
     * Mark task delivered.
     */
    public void markTaskDelivered() {
        this.taskDelivered = true;
    }

    /**
     * Is task delivered boolean.
     *
     * @return the boolean
     */
    public boolean isTaskDelivered() {
        return taskDelivered;
    }

    /**
     * Sets queue target.
     *
     * @param targetX the target x
     * @param targetY the target y
     */
    public void setQueueTarget(float targetX, float targetY) {
        this.queueTargetX = targetX;
        this.queueTargetY = targetY;
    }

    @Override
    public void update(float delta) {
        switch (state) {
            case SPAWNED:
                if (pathToStation != null && pathToStation.length >= 2) {
                    state = NpcState.MOVING_TO_STATION;
                }
                break;

            case MOVING_TO_STATION:
                moving = moveAlongPath(pathToStation, delta);
                if (!moving) {
                    state = NpcState.WAITING_IN_QUEUE;
                    waitTimer = 0f;
                }
                break;

            case WAITING_IN_QUEUE:
                moving = false;
                if (!Float.isNaN(queueTargetX)) {
                    float dx = queueTargetX - x;
                    float dy = queueTargetY - y;
                    float dist = (float) Math.sqrt(dx * dx + dy * dy);
                    if (dist > 2f) {
                        float step = SLIDE_SPEED * delta;
                        if (step >= dist) {
                            x = queueTargetX;
                            y = queueTargetY;
                        } else {
                            x += (dx / dist) * step;
                            y += (dy / dist) * step;
                        }
                        moving = true;
                        updateFacing(dx, dy);
                    }
                }
                break;

            case AT_STATION:
                waitTimer += delta;
                if (waitTimer > waitTimeout) {
                    beginLeaving();
                }
                break;

            case DEPARTING_HAPPY:
                moving = false;
                departTimer += delta;
                if (departTimer >= 1.0f) {
                    beginLeaving();
                }
                break;

            case LEAVING:
                moving = moveAlongPath(pathToExit, delta);
                if (!moving) {
                    state = NpcState.DONE;
                }
                break;

            case DONE:
                moving = false;
                break;
        }

        syncBounds();
        updateAnimation(delta);
    }

    private boolean moveAlongPath(float[] path, float delta) {
        if (path == null || path.length < 2) {
            return false;
        }

        int idx = currentWaypointIndex * 2;
        if (idx + 1 >= path.length) {
            return false;
        }

        float targetX = path[idx];
        float targetY = path[idx + 1];

        float dx = targetX - x;
        float dy = targetY - y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance < WAYPOINT_REACH_DISTANCE) {
            currentWaypointIndex++;
            return currentWaypointIndex * 2 + 1 < path.length;
        }

        float moveStep = speed * delta;
        float moveX = (dx / distance) * moveStep;
        float moveY = (dy / distance) * moveStep;

        x += moveX;
        y += moveY;

        updateFacing(dx, dy);
        return true;
    }

    private void updateFacing(float moveX, float moveY) {
        if (moveX == 0f && moveY == 0f) {
            return;
        }

        if (Math.abs(moveX) > Math.abs(moveY)) {
            facing = (moveX < 0f) ? Player.Facing.FRONT : Player.Facing.BACK;
        } else if (moveY != 0f) {
            facing = (moveY >= 0f) ? Player.Facing.RIGHT : Player.Facing.LEFT;
        }
    }

    private void updateAnimation(float delta) {
        if (moving) {
            animationTime += delta;
        }
    }

    private void syncBounds() {
        bounds.set(x - HITBOX_WIDTH / 2f, y, HITBOX_WIDTH, HITBOX_HEIGHT);
    }

    @Override
    public void move(float dx, float dy) {
        x += dx;
        y += dy;
    }

    @Override
    public void move(float targetX, float targetY, float delta) {

    }

    @Override
    public void render(SpriteBatch batch) {
    }

    /**
     * Gets state.
     *
     * @return the state
     */
    public NpcState getState() { return state; }

    /**
     * Sets state.
     *
     * @param newState the new state
     */
    public void setState(NpcState newState) { this.state = newState; }

    /**
     * Gets target station.
     *
     * @return the target station
     */
    public InteractiveObject getTargetStation() { return targetStation; }

    /**
     * Gets assigned task.
     *
     * @return the assigned task
     */
    public Task getAssignedTask() { return assignedTask; }

    /**
     * Gets bounds.
     *
     * @return the bounds
     */
    public Rectangle getBounds() { return bounds; }

    /**
     * Is done boolean.
     *
     * @return the boolean
     */
    public boolean isDone() { return state == NpcState.DONE; }

    /**
     * Gets facing.
     *
     * @return the facing
     */
    public Player.Facing getFacing() { return facing; }

    /**
     * Is moving boolean.
     *
     * @return the boolean
     */
    public boolean isMoving() { return moving; }

    /**
     * Gets animation time.
     *
     * @return the animation time
     */
    public float getAnimationTime() { return animationTime; }

    /**
     * Gets skin.
     *
     * @return the skin
     */
    public NpcSkin getSkin() { return skin; }
}
