package sk.fiit.ithelper.entity;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;

/**
 * Represents the player character in the game.
 * Holds state such as position, bounds, and score.
 */
public class Player extends Character {

    /**
     * The enum Facing.
     */
    public enum Facing {
        /**
         * Back facing.
         */
        BACK,
        /**
         * Left facing.
         */
        LEFT,
        /**
         * Front facing.
         */
        FRONT,
        /**
         * Right facing.
         */
        RIGHT
    }

    private static final int SHEET_ROWS = 4;
    private static final int SHEET_COLUMNS = 13;
    private static final int WALK_START_COLUMN = 1;
    private static final int WALK_FRAMES = 8;
    private static final float WALK_FRAME_DURATION = 0.12f;

    private static final int FRAME_INSET_LEFT = 0;
    private static final int FRAME_INSET_RIGHT = 0;
    private static final int FRAME_INSET_TOP = 0;
    private static final int FRAME_INSET_BOTTOM = 0;

    private static final int FRAME_CUT_WIDTH = 0;
    private static final int FRAME_CUT_OFFSET_X = 0;

    private static final float HITBOX_WIDTH = 28f;
    private static final float HITBOX_HEIGHT = 40f;
    private static final float RENDER_WIDTH = 88f;
    private static final float RENDER_HEIGHT = 96f;

    private final Rectangle bounds = new Rectangle();
    private int score;
    private TextureRegion[][] frames;
    private Facing facing = Facing.FRONT;
    private boolean moving;
    private float animationTime;

    /**
     * Instantiates a new Player.
     *
     * @param x the x
     * @param y the y
     */
    public Player(float x, float y) {
        super(x, y, 200f, "Player");
        this.score = 0;
        syncBounds();
    }

    @Override
    public void move(float dx, float dy) {
        x += dx;
        y += dy;
        syncBounds();
    }

    @Override
    public void move(float targetX, float targetY, float delta) {
        //
    }

    @Override
    public void update(float delta) {
        if (moving && delta > 0f) {
            animationTime += delta;
        }
        syncBounds();
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion frame = getCurrentFrame();
        if (batch == null || frame == null) {
            return;
        }

        float drawX = Math.round(x - RENDER_WIDTH / 2f);
        float drawY = Math.round(y);
        batch.draw(frame, drawX, drawY, RENDER_WIDTH, RENDER_HEIGHT);
    }

    /**
     * Gets speed.
     *
     * @return the speed
     */
    public float getSpeed() { return speed; }

    /**
     * Gets score.
     *
     * @return the score
     */
    public int getScore() {
        return score;
    }

    /**
     * Add score.
     *
     * @param points the points
     */
    public void addScore(int points) {
        if (points > 0) {
            score += points;
        }
    }

    /**
     * Sets position.
     *
     * @param x the x
     * @param y the y
     */
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        syncBounds();
    }

    /**
     * Sets texture.
     *
     * @param texture the texture
     */
    public void setTexture(Texture texture) {
        if (texture != null) {
            texture.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        }
        this.frames = splitFrames(texture);
        this.animationTime = 0f;
    }

    /**
     * Gets bounds.
     *
     * @return the bounds
     */
    public Rectangle getBounds() {
        return bounds;
    }

    /**
     * Gets facing.
     *
     * @return the facing
     */
    public Facing getFacing() {
        return facing;
    }

    /**
     * Is moving boolean.
     *
     * @return the boolean
     */
    public boolean isMoving() {
        return moving;
    }

    /**
     * Sets movement state.
     *
     * @param moveX  the move x
     * @param moveY  the move y
     * @param moving the moving
     */
    public void setMovementState(float moveX, float moveY, boolean moving) {
        Facing nextFacing = resolveFacing(moveX, moveY, this.facing);

        if (moving && !this.moving) {
            animationTime = 0f;
        }

        this.facing = nextFacing;
        this.moving = moving;
    }

    private void syncBounds() {
        bounds.set(x - HITBOX_WIDTH / 2f, y, HITBOX_WIDTH, HITBOX_HEIGHT);
    }

    private TextureRegion[][] splitFrames(Texture texture) {
        if (texture == null) {
            return null;
        }

        int frameWidth = texture.getWidth() / SHEET_COLUMNS;
        int frameHeight = texture.getHeight() / SHEET_ROWS;
        if (frameWidth <= 0 || frameHeight <= 0) {
            return null;
        }

        TextureRegion[][] result = new TextureRegion[SHEET_ROWS][SHEET_COLUMNS];
        int autoWidth = frameWidth - FRAME_INSET_LEFT - FRAME_INSET_RIGHT;
        int autoHeight = frameHeight - FRAME_INSET_TOP - FRAME_INSET_BOTTOM;
        int requestedWidth = (FRAME_CUT_WIDTH > 0) ? FRAME_CUT_WIDTH : autoWidth;
        int croppedWidth = Math.min(requestedWidth, frameWidth);

        for (int row = 0; row < SHEET_ROWS; row++) {
            int y = texture.getHeight() - ((row + 1) * frameHeight);
            for (int col = 0; col < SHEET_COLUMNS; col++) {
                int x = col * frameWidth;
                int sourceX = x + FRAME_INSET_LEFT + FRAME_CUT_OFFSET_X;
                int sourceY = y + FRAME_INSET_BOTTOM;

                int maxX = x + frameWidth - croppedWidth;
                if (sourceX < x) sourceX = x;
                if (sourceX > maxX) sourceX = maxX;

                result[row][col] = new TextureRegion(
                    texture,
                    sourceX,
                    sourceY,
                    croppedWidth,
                    autoHeight
                );
            }
        }

        return result;
    }

    private TextureRegion getCurrentFrame() {
        if (frames == null) {
            return null;
        }

        int row = facing.ordinal();
        int column = moving ? WALK_START_COLUMN + ((int) (animationTime / WALK_FRAME_DURATION) % WALK_FRAMES) : 0;
        return frames[row][column];
    }

    private Facing resolveFacing(float moveX, float moveY, Facing fallback) {
        if (moveX == 0f && moveY == 0f) {
            return fallback;
        }

        if (Math.abs(moveX) > Math.abs(moveY)) {
            return (moveX < 0f) ? Facing.FRONT : Facing.BACK;
        }

        if (moveY != 0f) {
            return (moveY >= 0f) ? Facing.RIGHT : Facing.LEFT;
        }

        return fallback;
    }
}
