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

public class SettingsScreen implements Screen {

    private final MainGame            game;
    private final OrthographicCamera  camera;
    private final StretchViewport     viewport;
    private final Stage               stage;
    private final ShapeRenderer       sr;
    private final Preferences         prefs;
    private final GlyphLayout         layout = new GlyphLayout();

    private static final String BG_PATH   = "ui/settings.png";
    private static final String SFX_CLICK = "sounds/sfx/sfx_button_click.ogg";
    private static final String SFX_TOG   = "sounds/sfx/sfx_toggle.ogg";

    // Toggle button layout
    private static final float TOG_W = 200f, TOG_H = 60f;
    private static final float TOG_X = (Constants.WORLD_WIDTH - TOG_W) * 0.5f;
    private static final float MUS_ON_Y  = 520f;
    private static final float MUS_OFF_Y = 440f;
    private static final float SFX_ON_Y  = 340f;
    private static final float SFX_OFF_Y = 260f;

    // Main Menu button
    private static final float MENU_W = Constants.BTN_WIDTH_SECONDARY;
    private static final float MENU_H = Constants.BTN_HEIGHT_SECONDARY;
    private static final float MENU_X = (Constants.WORLD_WIDTH - MENU_W) * 0.5f;
    private static final float MENU_Y = 120f;

    public SettingsScreen(MainGame game) {
        this.game  = game;
        this.prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        // Restore persisted state
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);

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
    private void playToggle() {
        if (game.sfxEnabled && game.manager.isLoaded(SFX_TOG, Sound.class))
            game.manager.get(SFX_TOG, Sound.class).play(0.5f);
    }

    private void playClick() {
        if (game.sfxEnabled && game.manager.isLoaded(SFX_CLICK, Sound.class))
            game.manager.get(SFX_CLICK, Sound.class).play(1f);
    }

    private void buildStage() {
        // Music ON
        addBtn(TOG_X, MUS_ON_Y, TOG_W, TOG_H, () -> {
            playToggle();
            game.musicEnabled = true;
            prefs.putBoolean(Constants.PREF_MUSIC, true); prefs.flush();
            if (game.currentMusic != null) game.currentMusic.play();
        });
        // Music OFF
        addBtn(TOG_X, MUS_OFF_Y, TOG_W, TOG_H, () -> {
            playToggle();
            game.musicEnabled = false;
            prefs.putBoolean(Constants.PREF_MUSIC, false); prefs.flush();
            if (game.currentMusic != null) game.currentMusic.pause();
        });
        // SFX ON
        addBtn(TOG_X, SFX_ON_Y, TOG_W, TOG_H, () -> {
            game.sfxEnabled = true;
            prefs.putBoolean(Constants.PREF_SFX, true); prefs.flush();
            playToggle();
        });
        // SFX OFF
        addBtn(TOG_X, SFX_OFF_Y, TOG_W, TOG_H, () -> {
            playToggle();
            game.sfxEnabled = false;
            prefs.putBoolean(Constants.PREF_SFX, false); prefs.flush();
        });
        // Main Menu
        addBtn(MENU_X, MENU_Y, MENU_W, MENU_H, () -> {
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

        // Background
        game.batch.begin();
        if (game.manager.isLoaded(BG_PATH, Texture.class))
            game.batch.draw(game.manager.get(BG_PATH, Texture.class),
                            0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Title
        game.fontTitle.setColor(1f, 0.0902f, 0.2667f, 1f);
        layout.setText(game.fontTitle, "SETTINGS");
        game.fontTitle.draw(game.batch, "SETTINGS",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 760f);
        game.fontTitle.setColor(1f, 1f, 1f, 1f);

        // Section: Music
        drawSectionLabel("MUSIC", 600f);
        drawActiveIndicator(game.musicEnabled, MUS_ON_Y, MUS_OFF_Y);

        // Section: SFX
        drawSectionLabel("SOUND FX", 400f);
        drawActiveIndicator(game.sfxEnabled, SFX_ON_Y, SFX_OFF_Y);

        game.batch.end();

        // Neon buttons
        String musOnColor  = game.musicEnabled  ? activeLabel("ON")  : inactiveLabel("ON");
        String musOffColor = !game.musicEnabled ? activeLabel("OFF") : inactiveLabel("OFF");
        String sfxOnColor  = game.sfxEnabled    ? activeLabel("ON")  : inactiveLabel("ON");
        String sfxOffColor = !game.sfxEnabled   ? activeLabel("OFF") : inactiveLabel("OFF");

        UiFactory.drawButton(sr, game.batch, game.fontBody, musOnColor,  TOG_X, MUS_ON_Y,  TOG_W, TOG_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, musOffColor, TOG_X, MUS_OFF_Y, TOG_W, TOG_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, sfxOnColor,  TOG_X, SFX_ON_Y,  TOG_W, TOG_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, sfxOffColor, TOG_X, SFX_OFF_Y, TOG_W, TOG_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, "MAIN MENU", MENU_X, MENU_Y, MENU_W, MENU_H);

        stage.act(delta);
        stage.draw();
    }

    /** Returns label text — active options show "* LABEL *" to hint selection */
    private String activeLabel(String s)   { return "* " + s + " *"; }
    private String inactiveLabel(String s) { return s; }

    private void drawSectionLabel(String text, float y) {
        game.fontSmall.setColor(0f, 0.898f, 1f, 1f); // accent
        layout.setText(game.fontSmall, text);
        game.fontSmall.draw(game.batch, text,
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, y);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);
    }

    private void drawActiveIndicator(boolean flag, float onY, float offY) {
        // draw a small accent dot left of the active toggle
        float dotX = TOG_X - 20f;
        float activeY = flag ? onY + TOG_H * 0.5f : offY + TOG_H * 0.5f;
        game.fontSmall.setColor(0f, 0.898f, 1f, 1f);
        game.fontSmall.draw(game.batch, ">", dotX, activeY + 10f);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);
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
