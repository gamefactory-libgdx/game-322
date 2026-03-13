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

public class LeaderboardScreen implements Screen {

    private final MainGame           game;
    private final OrthographicCamera camera;
    private final StretchViewport    viewport;
    private final Stage              stage;
    private final ShapeRenderer      sr;
    private final GlyphLayout        layout = new GlyphLayout();

    private static final String BG_PATH   = "ui/leaderboard.png";
    private static final String SFX_CLICK = "sounds/sfx/sfx_button_click.ogg";

    // Main Menu button
    private static final float MENU_W = Constants.BTN_WIDTH_SECONDARY;
    private static final float MENU_H = Constants.BTN_HEIGHT_SECONDARY;
    private static final float MENU_X = (Constants.WORLD_WIDTH - MENU_W) * 0.5f;
    private static final float MENU_Y = 60f;

    // Score list start
    private static final float LIST_TOP  = 680f;
    private static final float ROW_H     = 50f;

    public LeaderboardScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        // Restore settings
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);

        // Keep menu music playing (same-track guard in playMusic prevents restart)
        game.playMusic("sounds/music/music_menu.ogg");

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
    /**
     * Inserts {@code score} into the persisted top-10 list.
     * Scores are stored as score_0 … score_9 (descending order).
     */
    public static void addScore(int score) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = loadScores(prefs);

        // Insert and keep sorted descending
        for (int i = 0; i < scores.length; i++) {
            if (score > scores[i]) {
                // shift down
                for (int j = scores.length - 1; j > i; j--) {
                    scores[j] = scores[j - 1];
                }
                scores[i] = score;
                break;
            }
        }

        // Persist
        for (int i = 0; i < scores.length; i++) {
            prefs.putInteger(Constants.PREF_SCORE_PREFIX + i, scores[i]);
        }
        prefs.flush();
    }

    private static int[] loadScores(Preferences prefs) {
        int[] scores = new int[Constants.LEADERBOARD_MAX_ENTRIES];
        for (int i = 0; i < scores.length; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_SCORE_PREFIX + i, 0);
        }
        return scores;
    }

    // -----------------------------------------------------------------------
    private void buildStage() {
        Actor menuBtn = new Actor();
        menuBtn.setBounds(MENU_X, MENU_Y, MENU_W, MENU_H);
        menuBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float cx, float cy) {
                if (game.sfxEnabled && game.manager.isLoaded(SFX_CLICK, Sound.class))
                    game.manager.get(SFX_CLICK, Sound.class).play(1f);
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);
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

        // Title
        game.fontTitle.setColor(1f, 0.0902f, 0.2667f, 1f);
        layout.setText(game.fontTitle, "LEADERBOARD");
        game.fontTitle.draw(game.batch, "LEADERBOARD",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 770f);
        game.fontTitle.setColor(1f, 1f, 1f, 1f);

        // Column headers
        game.fontSmall.setColor(0f, 0.898f, 1f, 1f);
        game.fontSmall.draw(game.batch, "RANK", 60f,  LIST_TOP + 30f);
        game.fontSmall.draw(game.batch, "SCORE", 200f, LIST_TOP + 30f);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);

        // Score rows
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int[] scores = loadScores(prefs);

        for (int i = 0; i < scores.length; i++) {
            float rowY = LIST_TOP - (i + 1) * ROW_H;

            if (i == 0) {
                // Gold highlight for top score
                game.fontBody.setColor(0f, 0.898f, 1f, 1f);
            } else {
                game.fontBody.setColor(1f, 1f, 1f, 0.85f);
            }

            game.fontBody.draw(game.batch, "#" + (i + 1), 60f,  rowY);

            if (scores[i] > 0) {
                game.fontBody.draw(game.batch, String.valueOf(scores[i]), 200f, rowY);
            } else {
                game.fontSmall.setColor(0.5f, 0.5f, 0.5f, 0.6f);
                game.fontSmall.draw(game.batch, "---", 200f, rowY - 4f);
                game.fontSmall.setColor(1f, 1f, 1f, 1f);
            }
        }
        game.fontBody.setColor(1f, 1f, 1f, 1f);

        game.batch.end();

        UiFactory.drawButton(sr, game.batch, game.fontBody, "MAIN MENU", MENU_X, MENU_Y, MENU_W, MENU_H);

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
