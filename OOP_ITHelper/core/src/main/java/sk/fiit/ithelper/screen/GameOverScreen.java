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

/**
 * Screen shown when the player loses or the time runs out.
 */
public class GameOverScreen implements Screen {
    private final ITHelperGame game;
    private final int finalScore;
    private final Stage stage;
    private final BitmapFont font;

    /**
     * Instantiates a new Game over screen.
     *
     * @param game  the game
     * @param score the score
     */
    public GameOverScreen(ITHelperGame game, int score) {
        this.game = game;
        this.finalScore = score;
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
        Label title = new Label("GAME OVER", labelStyle);
        title.setFontScale(2.5f);

        Label scoreLabel = new Label("Final Score: " + finalScore, labelStyle);
        scoreLabel.setFontScale(1.5f);

        TextButton.TextButtonStyle buttonStyle = sk.fiit.ithelper.utils.UiUtils.createButtonStyle(font, Color.LIGHT_GRAY);

        TextButton restartBtn = new TextButton("Restart Game", buttonStyle);
        TextButton menuBtn = new TextButton("Main Menu", buttonStyle);

        restartBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });

        menuBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });

        table.add(title).padBottom(20).row();
        table.add(scoreLabel).padBottom(40).row();
        table.add(restartBtn).size(250, 50).padBottom(20).row();
        table.add(menuBtn).size(250, 50);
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
