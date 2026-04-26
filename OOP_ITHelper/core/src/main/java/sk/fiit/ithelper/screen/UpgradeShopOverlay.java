package sk.fiit.ithelper.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import sk.fiit.ithelper.core.LevelManager;

/**
 * An overlay for the upgrade shop.
 */
public class UpgradeShopOverlay {
    private final Stage stage;
    private final LevelManager levelManager;
    private final BitmapFont font;
    private final Texture backgroundTexture;
    private final Texture buttonBgTexture;
    private final Runnable closeCallback;

    private Label scoreLabel;

    /**
     * Instantiates a new Upgrade shop overlay.
     *
     * @param levelManager  the level manager
     * @param closeCallback the close callback
     */
    public UpgradeShopOverlay(LevelManager levelManager, Runnable closeCallback) {
        this.levelManager = levelManager;
        this.closeCallback = closeCallback;
        this.stage = new Stage(new FitViewport(800, 480));
        this.font = new BitmapFont();

        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(1, 1, 1, 0.85f);
        pixmap.fill();
        this.backgroundTexture = new Texture(pixmap);
        pixmap.dispose();

        Pixmap btnPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        btnPixmap.setColor(0.9f, 0.9f, 0.9f, 1f);
        btnPixmap.fill();
        this.buttonBgTexture = new Texture(btnPixmap);
        btnPixmap.dispose();

        initUI();
    }

    private void initUI() {
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Table window = new Table();
        window.setBackground(new TextureRegionDrawable(backgroundTexture));
        window.pad(40);

        Label.LabelStyle titleStyle = new Label.LabelStyle(font, Color.BLACK);
        Label title = new Label("UPGRADE SHOP", titleStyle);
        title.setFontScale(2f);

        scoreLabel = new Label("Available Points: " + levelManager.getTotalScore(), titleStyle);
        scoreLabel.setFontScale(1.2f);

        TextButton.TextButtonStyle btnStyle = sk.fiit.ithelper.utils.UiUtils.createButtonStyle(font, Color.LIGHT_GRAY);

        TextButton timeBtn = new TextButton("Time Extension +10s (100 pts)", btnStyle);
        TextButton speedBtn = new TextButton("Speed Boost +5% (100 pts)", btnStyle);
        TextButton closeBtn = new TextButton("Close [M]", btnStyle);

        timeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                levelManager.applyTimeUpgrade();
                updateLabels();
            }
        });

        speedBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                levelManager.applySpeedUpgrade();
                updateLabels();
            }
        });

        closeBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (closeCallback != null) closeCallback.run();
            }
        });

        window.add(title).padBottom(20).row();
        window.add(scoreLabel).padBottom(30).row();
        window.add(timeBtn).size(300, 50).padBottom(15).row();
        window.add(speedBtn).size(300, 50).padBottom(30).row();
        window.add(closeBtn).size(150, 40);

        root.add(window).center();
    }

    /**
     * Update labels.
     */
    public void updateLabels() {
        scoreLabel.setText("Available Points: " + levelManager.getTotalScore());
    }

    /**
     * Render.
     *
     * @param delta the delta
     */
    public void render(float delta) {
        stage.act(delta);
        stage.draw();
    }

    /**
     * Update viewport.
     *
     * @param width  the width
     * @param height the height
     */
    public void updateViewport(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Gets stage.
     *
     * @return the stage
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Dispose.
     */
    public void dispose() {
        stage.dispose();
        font.dispose();
        backgroundTexture.dispose();
        buttonBgTexture.dispose();
    }
}
