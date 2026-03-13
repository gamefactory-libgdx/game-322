package com.asocity.laserdodge301276.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.asocity.laserdodge301276.Constants;
import com.asocity.laserdodge301276.MainGame;
import com.asocity.laserdodge301276.UiFactory;

public class GameOverScreen implements Screen {

    private final MainGame           game;
    private final int                score;
    private final int                energyEarned;  // energy (currency) earned this run
    private final OrthographicCamera camera;
    private final StretchViewport    viewport;
    private final Stage              stage;
    private final ShapeRenderer      sr;
    private final GlyphLayout        layout = new GlyphLayout();

    private final int personalBest;

    private static final String BG_PATH   = "ui/game_over.png";
    private static final String SFX_CLICK = "sounds/sfx/sfx_button_click.ogg";

    // Button layout
    private static final float BTN_W  = Constants.BTN_WIDTH_PRIMARY;
    private static final float BTN_H  = Constants.BTN_HEIGHT_PRIMARY;
    private static final float BTN_X  = (Constants.WORLD_WIDTH - BTN_W) * 0.5f;
    private static final float RETRY_Y = 200f;
    private static final float MENU_Y  = 110f;

    /**
     * @param game         the game instance
     * @param score        score achieved this run
     * @param energyEarned energy (coins) earned this run
     */
    public GameOverScreen(MainGame game, int score, int energyEarned) {
        this.game         = game;
        this.score        = score;
        this.energyEarned = energyEarned;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        // Persist score, update high score, accumulate energy
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int prevBest = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        personalBest = Math.max(prevBest, score);
        if (personalBest > prevBest) prefs.putInteger(Constants.PREF_HIGH_SCORE, personalBest);

        int currentEnergy = prefs.getInteger(Constants.PREF_ENERGY, 0);
        prefs.putInteger(Constants.PREF_ENERGY, currentEnergy + energyEarned);
        prefs.flush();

        LeaderboardScreen.addScore(score);

        // Restore settings
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);

        game.playMusicOnce("sounds/music/music_game_over.ogg");

        buildStage();

        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        }));
    }

    // -----------------------------------------------------------------------
    private void playClick() {
        if (game.sfxEnabled && game.manager.isLoaded(SFX_CLICK, Sound.class))
            game.manager.get(SFX_CLICK, Sound.class).play(1f);
    }

    private void buildStage() {
        // Retry — fresh instance of arena selection
        addBtn(BTN_X, RETRY_Y, BTN_W, BTN_H, () -> {
            playClick();
            game.setScreen(new ArenaSelectScreen(game));
        });
        // Main Menu
        addBtn(BTN_X, MENU_Y, BTN_W, BTN_H, () -> {
            playClick();
            game.setScreen(new MainMenuScreen(game));
        });
    }

    private void addBtn(float x, float y, float w, float h, Runnable action) {
        Actor a = new Actor();
        a.setBounds(x, y, w, h);
        a.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float cx, float cy) { action.run(); }
        });
        stage.addActor(a);
    }

    // -----------------------------------------------------------------------
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.039f, 0.039f, 0.039f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        sr.setProjectionMatrix(camera.combined);

        game.batch.begin();

        // Background
        if (game.manager.isLoaded(BG_PATH, Texture.class))
            game.batch.draw(game.manager.get(BG_PATH, Texture.class),
                            0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // "GAME OVER" title
        game.fontTitle.setColor(1f, 0.0902f, 0.2667f, 1f);
        layout.setText(game.fontTitle, "GAME OVER");
        game.fontTitle.draw(game.batch, "GAME OVER",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 760f);
        game.fontTitle.setColor(1f, 1f, 1f, 1f);

        // Score
        String scoreStr = "SCORE  " + score;
        game.fontScore.setColor(0f, 0.898f, 1f, 1f); // accent
        layout.setText(game.fontScore, scoreStr);
        game.fontScore.draw(game.batch, scoreStr,
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 650f);
        game.fontScore.setColor(1f, 1f, 1f, 1f);

        // Personal best
        String pbStr = "BEST  " + personalBest;
        game.fontBody.setColor(1f, 1f, 1f, 1f);
        layout.setText(game.fontBody, pbStr);
        game.fontBody.draw(game.batch, pbStr,
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 560f);

        // Energy earned
        String energyStr = "ENERGY EARNED  +" + energyEarned;
        game.fontSmall.setColor(0f, 0.898f, 1f, 0.85f);
        layout.setText(game.fontSmall, energyStr);
        game.fontSmall.draw(game.batch, energyStr,
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 490f);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);

        // New best banner
        if (score > 0 && score == personalBest) {
            game.fontSmall.setColor(1f, 0.0902f, 0.2667f, 1f);
            String nb = "NEW PERSONAL BEST!";
            layout.setText(game.fontSmall, nb);
            game.fontSmall.draw(game.batch, nb,
                    (Constants.WORLD_WIDTH - layout.width) * 0.5f, 430f);
            game.fontSmall.setColor(1f, 1f, 1f, 1f);
        }

        game.batch.end();

        UiFactory.drawButton(sr, game.batch, game.fontBody, "RETRY",     BTN_X, RETRY_Y, BTN_W, BTN_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, "MAIN MENU", BTN_X, MENU_Y,  BTN_W, BTN_H);

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void show()    {}
    @Override public void hide()    {}
    @Override public void pause()   {}
    @Override public void resume()  {}

    @Override
    public void dispose() {
        stage.dispose();
        sr.dispose();
    }
}
