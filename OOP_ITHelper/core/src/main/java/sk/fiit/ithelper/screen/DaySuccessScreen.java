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
import sk.fiit.ithelper.utils.SaveManager;

/**
 * Screen shown after completing a game day.
 */
public class DaySuccessScreen implements Screen {
    private final ITHelperGame game;
    private final GameWorld world;
    private final Stage stage;
    private final BitmapFont font;

    /**
     * Instantiates a new Day success screen.
     *
     * @param game  the game
     * @param world the world
     */
    public DaySuccessScreen(ITHelperGame game, GameWorld world) {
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

        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.BLACK);
        Label title = new Label("DAY " + world.getLevelManager().getCurrentDay() + " COMPLETED!", labelStyle);
        title.setFontScale(2.0f);

        TextButton.TextButtonStyle buttonStyle = sk.fiit.ithelper.utils.UiUtils.createButtonStyle(font, Color.LIGHT_GRAY);

        TextButton nextDayBtn = new TextButton("Continue (Next Day)", buttonStyle);
        TextButton saveBtn = new TextButton("Save & Menu", buttonStyle);
        TextButton menuBtn = new TextButton("Main Menu (Exit)", buttonStyle);

        nextDayBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                world.clearAllHighlights();
                world.getLevelManager().nextDay();
                world.getGameTimer().reset(0);
                game.setScreen(new GameScreen(game, world));
            }
        });

        saveBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (world.getLevelManager().isInfiniteMode()) return;
                SaveManager sm = new SaveManager();
                sm.saveGame(
                        world.getPlayer().getScore(),
                        0,
                        world.getLevelManager().getCurrentDay() + 1,
                        world.getLevelManager().getTimeBonus(),
                        world.getLevelManager().getSpeedBonus());
                game.setScreen(new MenuScreen(game));
            }
        });

        menuBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        table.add(title).padBottom(40).row();
        table.add(nextDayBtn).size(250, 50).padBottom(15).row();
        if (!world.getLevelManager().isInfiniteMode()) {
            table.add(saveBtn).size(250, 50).padBottom(15).row();
        }
        table.add(menuBtn).size(250, 50).padBottom(15).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(1, 1, 1, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void show() {
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
    }
}
