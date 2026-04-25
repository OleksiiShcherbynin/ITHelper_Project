package sk.fiit.ithelper.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import sk.fiit.ithelper.core.GameWorld;
import sk.fiit.ithelper.entity.Npc;
import sk.fiit.ithelper.entity.NpcSkin;
import sk.fiit.ithelper.entity.RoomObject;

import java.util.EnumMap;
import java.util.Map;

/**
 * The type Game world renderer.
 */
public class GameWorldRenderer {

    private static final int SHEET_ROWS = 4;
    private static final int SHEET_COLUMNS = 13;
    private static final int WALK_START_COLUMN = 1;
    private static final int WALK_FRAMES = 8;
    private static final float WALK_FRAME_DURATION = 0.12f;
    private static final float RENDER_WIDTH = 88f;
    private static final float RENDER_HEIGHT = 96f;

    private final SpriteBatch batch;
    private final BitmapFont font;
    private final Map<NpcSkin, Texture> npcTextures = new EnumMap<>(NpcSkin.class);
    private final Map<NpcSkin, TextureRegion[][]> npcFramesMap = new EnumMap<>(NpcSkin.class);

    /**
     * Instantiates a new Game world renderer.
     *
     * @param batch the batch
     * @param font  the font
     */
    public GameWorldRenderer(SpriteBatch batch, BitmapFont font) {
        this.batch = batch;
        this.font = font;
        loadNpcSkin(NpcSkin.STUDENT, "characters/student/walk.png");
        loadNpcSkin(NpcSkin.TEACHER, "characters/teacher/walk.png");
        loadNpcSkin(NpcSkin.DEAN, "characters/dean/walk.png");
    }

    private void loadNpcSkin(NpcSkin skin, String path) {
        Texture tex = new Texture(Gdx.files.internal(path));
        npcTextures.put(skin, tex);
        npcFramesMap.put(skin, splitFrames(tex));
    }

    /**
     * Render.
     *
     * @param gameWorld the game world
     * @param camera    the camera
     */
    public void render(GameWorld gameWorld, OrthographicCamera camera) {
        if (gameWorld == null || camera == null) {
            return;
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (RoomObject obj : gameWorld.getObjects()) {
            obj.render(batch);
        }
        for (Npc npc : gameWorld.getNpcs()) {
            renderNpc(npc);
        }
        gameWorld.getPlayer().render(batch);
        batch.end();
    }

    private void renderNpc(Npc npc) {
        TextureRegion[][] frames = npcFramesMap.get(npc.getSkin());
        if (frames == null) {
            frames = npcFramesMap.get(NpcSkin.STUDENT);
        }

        int row = npc.getFacing().ordinal();
        int column = npc.isMoving()
            ? WALK_START_COLUMN + ((int) (npc.getAnimationTime() / WALK_FRAME_DURATION) % WALK_FRAMES)
            : 0;
        TextureRegion frame = frames[row][column];

        float drawX = Math.round(npc.getX() - RENDER_WIDTH / 2f);
        float drawY = Math.round(npc.getY());
        batch.draw(frame, drawX, drawY, RENDER_WIDTH, RENDER_HEIGHT);

        String indicator = resolveIndicator(npc);
        if (!indicator.isEmpty()) {
            float textX = drawX + RENDER_WIDTH / 2f - 4f;
            float textY = drawY + RENDER_HEIGHT + 15f;
            font.setColor(com.badlogic.gdx.graphics.Color.RED);
            font.draw(batch, indicator, textX, textY);
            font.setColor(com.badlogic.gdx.graphics.Color.YELLOW);
        }
    }

    private String resolveIndicator(Npc npc) {
        switch (npc.getState()) {
            case MOVING_TO_STATION:
            case SPAWNED:
                return "!";
            case WAITING_IN_QUEUE:
                return "...";
            case DEPARTING_HAPPY:
                return "\u2713";
            default:
                return "";
        }
    }

    private TextureRegion[][] splitFrames(Texture texture) {
        int frameWidth = texture.getWidth() / SHEET_COLUMNS;
        int frameHeight = texture.getHeight() / SHEET_ROWS;

        TextureRegion[][] result = new TextureRegion[SHEET_ROWS][SHEET_COLUMNS];
        for (int row = 0; row < SHEET_ROWS; row++) {
            int y = texture.getHeight() - ((row + 1) * frameHeight);
            for (int col = 0; col < SHEET_COLUMNS; col++) {
                int x = col * frameWidth;
                result[row][col] = new TextureRegion(texture, x, y, frameWidth, frameHeight);
            }
        }
        return result;
    }

    /**
     * Dispose.
     */
    public void dispose() {
        for (Texture tex : npcTextures.values()) {
            tex.dispose();
        }
    }
}
