package sk.fiit.ithelper.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import sk.fiit.ithelper.ITHelperGame;
import sk.fiit.ithelper.core.GameWorld;
import sk.fiit.ithelper.utils.UiUtils;

/**
 * Screen shown after completing all 5 days.
 */
public class VictoryScreen implements Screen {
    private final ITHelperGame game;
    private final GameWorld world;
    private final Stage stage;
    private final BitmapFont font;

    /**
     * Instantiates a new Victory screen.
     *
     * @param game  the game
     * @param world the world
     */
    public VictoryScreen(ITHelperGame game, GameWorld world) {
        this.game = game;
        this.world = world;
        this.stage = new Stage(new FitViewport(800, 480));
        this.font = new BitmapFont();
        initUI();
    }

    private void initUI() {
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle titleStyle = new Label.LabelStyle(font, Color.GOLD);
        Label title = new Label("CONGRATULATIONS! YOU SAVED THE OFFICE!", titleStyle);
        title.setFontScale(2.0f);

        Label.LabelStyle infoStyle = new Label.LabelStyle(font, Color.BLACK);
        String timeStr = UiUtils.formatTime(world.getLevelManager().getTotalElapsedTime());
        Label timeLabel = new Label("Total Time Spent: " + timeStr, infoStyle);
        timeLabel.setFontScale(1.5f);

        TextButton.TextButtonStyle btnStyle = UiUtils.createButtonStyle(font, Color.LIGHT_GRAY);

        TextButton endlessBtn = new TextButton("Enter Endless Mode (No saving)", btnStyle);
        TextButton menuBtn = new TextButton("Exit to Main Menu", btnStyle);

        endlessBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                world.clearAllHighlights();
                world.getLevelManager().setInfiniteMode(true);
                world.getLevelManager().nextDay();
                world.getGameTimer().reset(0);
                game.setScreen(new GameScreen(game, world));
            }
        });

        menuBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        table.add(title).padBottom(20).row();
        table.add(timeLabel).padBottom(40).row();
        table.add(endlessBtn).size(350, 50).padBottom(15).row();
        table.add(menuBtn).size(350, 50).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.9f, 0.9f, 1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); font.dispose(); }
}
