package sk.fiit.ithelper.entity;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.station.InteractiveObject;
import sk.fiit.ithelper.task.Task;

public class Npc extends Character {

    private static final float HITBOX_WIDTH = 28f;
    private static final float HITBOX_HEIGHT = 40f;
    private static final float WAYPOINT_REACH_DISTANCE = 15f;

    private NpcState state;
    private InteractiveObject targetStation;
    private Task assignedTask;
    private final Rectangle bounds;

    private float[] waypoints;
    private int currentWaypointIndex;
    private float waitTimer;
    private float stateChangeTime;

    private float animationTime;
    private Player.Facing facing = Player.Facing.FRONT;

    public Npc(float x, float y, String name) {
        super(x, y, 150f, name);
        this.state = NpcState.SPAWNED;
        this.bounds = new Rectangle(x - HITBOX_WIDTH / 2f, y, HITBOX_WIDTH, HITBOX_HEIGHT);
        this.currentWaypointIndex = 0;
        this.waitTimer = 0f;
        this.stateChangeTime = 0f;
        this.animationTime = 0f;
    }

    public void setWaypoints(float[] points) {
        this.waypoints = points;
        this.currentWaypointIndex = 0;
    }

    public void setTargetStation(InteractiveObject station) {
        this.targetStation = station;
        this.state = NpcState.MOVING_TO_STATION;
    }

    public void setAssignedTask(Task task) {
        this.assignedTask = task;
    }

    @Override
    public void update(float delta) {
        stateChangeTime += delta;

        switch (state) {
            case SPAWNED:
                if (waypoints != null && waypoints.length >= 2) {
                    state = NpcState.MOVING_TO_STATION;
                }
                break;

            case MOVING_TO_STATION:
                moveAlongWaypoints(delta);
                break;

            case AT_STATION:
                waitTimer += delta;
                if (waitTimer > 2f) {
                    state = NpcState.LEAVING;
                    waitTimer = 0f;
                    currentWaypointIndex = 0;
                }
                break;

            case LEAVING:
                moveAlongWaypoints(delta);
                break;

            case DONE:
                break;
        }

        syncBounds();
        updateAnimation();
    }

    private void moveAlongWaypoints(float delta) {
        if (waypoints == null || waypoints.length < 2) {
            return;
        }

        int idx = currentWaypointIndex * 2;
        if (idx + 1 >= waypoints.length) {
            if (state == NpcState.LEAVING) {
                state = NpcState.DONE;
            }
            return;
        }

        float targetX = waypoints[idx];
        float targetY = waypoints[idx + 1];

        float dx = targetX - x;
        float dy = targetY - y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        if (distance < WAYPOINT_REACH_DISTANCE) {
            currentWaypointIndex++;
            return;
        }

        float moveStep = speed * delta;
        float moveX = (dx / distance) * moveStep;
        float moveY = (dy / distance) * moveStep;

        x += moveX;
        y += moveY;

        updateFacing(dx, dy);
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

    private void updateAnimation() {
        animationTime += 0.016f;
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

    public NpcState getState() { return state; }
    public void setState(NpcState newState) { this.state = newState; this.stateChangeTime = 0f; }
    public InteractiveObject getTargetStation() { return targetStation; }
    public Task getAssignedTask() { return assignedTask; }
    public Rectangle getBounds() { return bounds; }
}
