package com.asocity.laserdodge301276.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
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

public class ArenaSelectScreen implements Screen {

    private final MainGame           game;
    private final OrthographicCamera camera;
    private final StretchViewport    viewport;
    private final Stage              stage;
    private final ShapeRenderer      sr;
    private final GlyphLayout        layout = new GlyphLayout();

    private static final String BG_PATH   = "ui/arena_select.png";
    private static final String SFX_CLICK = "sounds/sfx/sfx_button_click.ogg";
    private static final String SFX_BACK  = "sounds/sfx/sfx_button_back.ogg";

    // Arena card dimensions
    private static final float CARD_W  = 340f;
    private static final float CARD_H  = 110f;
    private static final float CARD_X  = (Constants.WORLD_WIDTH - CARD_W) * 0.5f;
    private static final float CARD_Y0 = 560f;  // Cyber Grid
    private static final float CARD_Y1 = 430f;  // Space Station
    private static final float CARD_Y2 = 300f;  // Lab

    // Bottom buttons
    private static final float BTN_W  = Constants.BTN_WIDTH_SECONDARY;
    private static final float BTN_H  = Constants.BTN_HEIGHT_SECONDARY;
    private static final float SHOP_X = 20f;
    private static final float HTP_X  = Constants.WORLD_WIDTH - 20f - BTN_W;
    private static final float BOT_Y  = 80f;

    // Primary color components (#FF1744)
    private static final float PR = 1.000f, PG = 0.0902f, PB = 0.2667f;
    // Accent color components (#00E5FF)
    private static final float AR = 0f, AG = 0.898f, AB = 1f;

    public ArenaSelectScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        loadAssets();
        game.playMusic("sounds/music/music_menu.ogg");
        buildStage();

        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    playSfx(SFX_BACK);
                    game.setScreen(new MainMenuScreen(game));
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
        if (!m.isLoaded("backgrounds/bg_lab.png",          Texture.class)) m.load("backgrounds/bg_lab.png",          Texture.class);
        if (!m.isLoaded("backgrounds/bg_space_station.png",Texture.class)) m.load("backgrounds/bg_space_station.png",Texture.class);
        if (!m.isLoaded("backgrounds/bg_cyber_grid.png",   Texture.class)) m.load("backgrounds/bg_cyber_grid.png",   Texture.class);
        if (!m.isLoaded("ui/shop.png",       Texture.class)) m.load("ui/shop.png",       Texture.class);
        if (!m.isLoaded("ui/how_to_play.png",Texture.class)) m.load("ui/how_to_play.png",Texture.class);
        if (!m.isLoaded(SFX_CLICK, Sound.class)) m.load(SFX_CLICK, Sound.class);
        if (!m.isLoaded(SFX_BACK,  Sound.class)) m.load(SFX_BACK,  Sound.class);
        // Pre-load all game sounds
        loadSfxIfNeeded("sounds/sfx/sfx_jump.ogg");
        loadSfxIfNeeded("sounds/sfx/sfx_hit.ogg");
        loadSfxIfNeeded("sounds/sfx/sfx_game_over.ogg");
        loadSfxIfNeeded("sounds/sfx/sfx_power_up.ogg");
        loadSfxIfNeeded("sounds/sfx/sfx_laser.ogg");
        loadSfxIfNeeded("sounds/sfx/sfx_laser2.ogg");
        loadSfxIfNeeded("sounds/sfx/sfx_shoot.ogg");
        loadSfxIfNeeded("sounds/sfx/sfx_toggle.ogg");
        // Player skins
        loadTexIfNeeded("sprites/SideBlasterOGApre1.png");
        loadTexIfNeeded("sprites/SideBlasterOGApre2.png");
        loadTexIfNeeded("sprites/SideBlasterOGApre3.png");
        m.finishLoading();
    }

    private void loadSfxIfNeeded(String path) {
        if (!game.manager.isLoaded(path, Sound.class)) game.manager.load(path, Sound.class);
    }

    private void loadTexIfNeeded(String path) {
        if (!game.manager.isLoaded(path, Texture.class)) game.manager.load(path, Texture.class);
    }

    private void playSfx(String path) {
        if (game.sfxEnabled && game.manager.isLoaded(path, Sound.class))
            game.manager.get(path, Sound.class).play(1f);
    }

    // -----------------------------------------------------------------------
    private void buildStage() {
        // Lab arena card
        addCard(CARD_X, CARD_Y2, CARD_W, CARD_H, () -> {
            playSfx(SFX_CLICK);
            game.setScreen(new GameScreen(game, Constants.ARENA_LAB));
        });
        // Space Station arena card
        addCard(CARD_X, CARD_Y1, CARD_W, CARD_H, () -> {
            playSfx(SFX_CLICK);
            game.setScreen(new GameScreen(game, Constants.ARENA_SPACE_STATION));
        });
        // Cyber Grid arena card
        addCard(CARD_X, CARD_Y0, CARD_W, CARD_H, () -> {
            playSfx(SFX_CLICK);
            game.setScreen(new GameScreen(game, Constants.ARENA_CYBER_GRID));
        });
        // Shop button
        addCard(SHOP_X, BOT_Y, BTN_W, BTN_H, () -> {
            playSfx(SFX_CLICK);
            game.setScreen(new ShopScreen(game));
        });
        // How To Play button
        addCard(HTP_X, BOT_Y, BTN_W, BTN_H, () -> {
            playSfx(SFX_CLICK);
            game.setScreen(new HowToPlayScreen(game));
        });
        // Back to main menu (invisible actor at top-left)
    }

    private void addCard(float x, float y, float w, float h, Runnable action) {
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
        game.fontTitle.setColor(AR, AG, AB, 1f);
        layout.setText(game.fontTitle, "SELECT ARENA");
        game.fontTitle.draw(game.batch, "SELECT ARENA",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 795f);
        game.fontTitle.setColor(1f, 1f, 1f, 1f);

        // Draw arena labels on cards
        drawArenaCard(CARD_X, CARD_Y2, CARD_W, CARD_H, "LAB",           "Moderate Patterns");
        drawArenaCard(CARD_X, CARD_Y1, CARD_W, CARD_H, "SPACE STATION", "Fast Patterns");
        drawArenaCard(CARD_X, CARD_Y0, CARD_W, CARD_H, "CYBER GRID",    "Complex Patterns");

        game.batch.end();

        // Neon card borders
        drawCardBorder(CARD_X, CARD_Y2, CARD_W, CARD_H);
        drawCardBorder(CARD_X, CARD_Y1, CARD_W, CARD_H);
        drawCardBorder(CARD_X, CARD_Y0, CARD_W, CARD_H);

        // Bottom buttons
        UiFactory.drawButton(sr, game.batch, game.fontBody, "SHOP",        SHOP_X, BOT_Y, BTN_W, BTN_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, "HOW TO PLAY", HTP_X,  BOT_Y, BTN_W, BTN_H);

        stage.act(delta);
        stage.draw();
    }

    private void drawArenaCard(float x, float y, float w, float h, String name, String subtitle) {
        // Labels drawn inside batch.begin/end in render()
        game.fontBody.setColor(AR, AG, AB, 1f);
        layout.setText(game.fontBody, name);
        game.fontBody.draw(game.batch, name, x + 20f, y + h * 0.65f + layout.height * 0.5f);
        game.fontBody.setColor(1f, 1f, 1f, 1f);

        game.fontSmall.setColor(1f, 1f, 1f, 0.7f);
        layout.setText(game.fontSmall, subtitle);
        game.fontSmall.draw(game.batch, subtitle, x + 20f, y + h * 0.35f + layout.height * 0.5f);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);
    }

    private void drawCardBorder(float x, float y, float w, float h) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.039f, 0.039f, 0.039f, 0.80f);
        sr.rect(x, y, w, h);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        Gdx.gl20.glLineWidth(2f);
        sr.setColor(AR, AG, AB, 0.8f);
        sr.rect(x, y, w, h);
        sr.end();
        Gdx.gl20.glLineWidth(1f);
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
