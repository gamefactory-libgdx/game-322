package com.asocity.laserdodge301276.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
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

public class MainMenuScreen implements Screen {

    private final MainGame       game;
    private final OrthographicCamera camera;
    private final StretchViewport    viewport;
    private final Stage              stage;
    private final ShapeRenderer      sr;
    private final GlyphLayout        layout = new GlyphLayout();

    // Asset paths
    private static final String BG_PATH   = "ui/main_menu.png";
    private static final String MUS_MENU  = "sounds/music/music_menu.ogg";
    private static final String MUS_PLAY  = "sounds/music/music_gameplay.ogg";
    private static final String MUS_OVER  = "sounds/music/music_game_over.ogg";
    private static final String SFX_CLICK = "sounds/sfx/sfx_button_click.ogg";
    private static final String SFX_BACK  = "sounds/sfx/sfx_button_back.ogg";
    private static final String SFX_TOG   = "sounds/sfx/sfx_toggle.ogg";

    // Button layout
    private static final float BTN_W  = Constants.BTN_WIDTH_PRIMARY;
    private static final float BTN_H  = Constants.BTN_HEIGHT_PRIMARY;
    private static final float BTN_X  = (Constants.WORLD_WIDTH  - BTN_W) * 0.5f;
    private static final float BTN_Y3 = 200f;  // PLAY
    private static final float BTN_Y2 = 310f;  // SETTINGS
    private static final float BTN_Y1 = 420f;  // LEADERBOARD

    public MainMenuScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        loadAssets();

        // Restore persisted settings
        var prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);

        game.playMusic(MUS_MENU);

        buildStage();

        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    Gdx.app.exit();
                    return true;
                }
                return false;
            }
        }));
    }

    // -----------------------------------------------------------------------
    private void loadAssets() {
        var m = game.manager;
        if (!m.isLoaded(BG_PATH,   Texture.class)) m.load(BG_PATH,   Texture.class);
        if (!m.isLoaded(MUS_MENU,  Music.class))   m.load(MUS_MENU,  Music.class);
        if (!m.isLoaded(MUS_PLAY,  Music.class))   m.load(MUS_PLAY,  Music.class);
        if (!m.isLoaded(MUS_OVER,  Music.class))   m.load(MUS_OVER,  Music.class);
        if (!m.isLoaded(SFX_CLICK, Sound.class))   m.load(SFX_CLICK, Sound.class);
        if (!m.isLoaded(SFX_BACK,  Sound.class))   m.load(SFX_BACK,  Sound.class);
        if (!m.isLoaded(SFX_TOG,   Sound.class))   m.load(SFX_TOG,   Sound.class);
        // Pre-load backgrounds for standard screens
        if (!m.isLoaded("ui/settings.png",   Texture.class)) m.load("ui/settings.png",   Texture.class);
        if (!m.isLoaded("ui/game_over.png",  Texture.class)) m.load("ui/game_over.png",  Texture.class);
        if (!m.isLoaded("ui/leaderboard.png",Texture.class)) m.load("ui/leaderboard.png",Texture.class);
        m.finishLoading();
    }

    private void playClick() {
        if (game.sfxEnabled) game.manager.get(SFX_CLICK, Sound.class).play(1f);
    }

    // -----------------------------------------------------------------------
    private void buildStage() {
        addBtn(BTN_Y3, () -> { playClick(); game.setScreen(new ArenaSelectScreen(game)); });
        addBtn(BTN_Y2, () -> { playClick(); game.setScreen(new SettingsScreen(game)); });
        addBtn(BTN_Y1, () -> { playClick(); game.setScreen(new LeaderboardScreen(game)); });
    }

    private void addBtn(float y, Runnable action) {
        Actor a = new Actor();
        a.setBounds(BTN_X, y, BTN_W, BTN_H);
        a.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) { action.run(); }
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

        // Background
        game.batch.begin();
        game.batch.draw(game.manager.get(BG_PATH, Texture.class),
                        0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Title
        game.fontTitle.setColor(1f, 0.0902f, 0.2667f, 1f); // primary #FF1744
        layout.setText(game.fontTitle, "LASER DODGE");
        game.fontTitle.draw(game.batch, "LASER DODGE",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 740f);
        game.fontTitle.setColor(1f, 1f, 1f, 1f);

        // Subtitle
        game.fontSmall.setColor(0f, 0.898f, 1f, 1f); // accent #00E5FF
        layout.setText(game.fontSmall, "SURVIVE THE GRID");
        game.fontSmall.draw(game.batch, "SURVIVE THE GRID",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 680f);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);
        game.batch.end();

        // Neon buttons
        UiFactory.drawButton(sr, game.batch, game.fontBody, "PLAY",        BTN_X, BTN_Y3, BTN_W, BTN_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, "SETTINGS",    BTN_X, BTN_Y2, BTN_W, BTN_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, "LEADERBOARD", BTN_X, BTN_Y1, BTN_W, BTN_H);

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
