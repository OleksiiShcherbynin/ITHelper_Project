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
import sk.fiit.ithelper.utils.SaveManager;

/**
 * Main Menu screen with Start and Load options.
 */
public class MenuScreen implements Screen {
    private final ITHelperGame game;
    private final Stage stage;
    private final BitmapFont font;

    /**
     * Instantiates a new Menu screen.
     *
     * @param game the game
     */
    public MenuScreen(ITHelperGame game) {
        this.game = game;
        this.stage = new Stage(new FitViewport(800, 480));
        this.font = new BitmapFont();
        this.font.setColor(Color.BLACK);
        initUI();
    }

    private void initUI() {
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle labelStyle = new Label.LabelStyle(font, Color.BLACK);
        Label title = new Label("IT HELPER", labelStyle);
        title.setFontScale(2.5f);

        TextButton.TextButtonStyle buttonStyle = sk.fiit.ithelper.utils.UiUtils.createButtonStyle(font, Color.LIGHT_GRAY);

        TextButton startBtn = new TextButton("New Game", buttonStyle);
        TextButton loadBtn = new TextButton("Load Game", buttonStyle);
        TextButton exitBtn = new TextButton("Exit", buttonStyle);

        startBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });

        loadBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                SaveManager sm = new SaveManager();
                SaveManager.GameStateData data = sm.loadGame();
                if (data != null) {
                    game.setScreen(new GameScreen(game, data));
                }
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        table.add(title).padBottom(50).row();
        table.add(startBtn).size(250, 50).padBottom(20).row();
        table.add(loadBtn).size(250, 50).padBottom(20).row();
        table.add(exitBtn).size(250, 50);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(1, 1, 1, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
    }
}
