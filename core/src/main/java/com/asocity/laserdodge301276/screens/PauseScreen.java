package com.asocity.laserdodge301276.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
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

/**
 * Pause screen. Holds a reference to the paused GameScreen instance so it
 * can return to it (resume) without losing game state.
 */
public class PauseScreen implements Screen {

    private final MainGame           game;
    private final GameScreen         gameScreen;   // reference for resume
    private final OrthographicCamera camera;
    private final StretchViewport    viewport;
    private final Stage              stage;
    private final ShapeRenderer      sr;
    private final GlyphLayout        layout = new GlyphLayout();

    private static final String SFX_CLICK = "sounds/sfx/sfx_button_click.ogg";
    private static final String SFX_BACK  = "sounds/sfx/sfx_button_back.ogg";

    // Button layout
    private static final float BTN_W   = Constants.BTN_WIDTH_PRIMARY;
    private static final float BTN_H   = Constants.BTN_HEIGHT_PRIMARY;
    private static final float BTN_X   = (Constants.WORLD_WIDTH - BTN_W) * 0.5f;
    private static final float RESUME_Y  = 460f;
    private static final float RESTART_Y = 360f;
    private static final float MENU_Y    = 260f;

    // Colors
    private static final float PR = 1.000f, PG = 0.0902f, PB = 0.2667f; // #FF1744
    private static final float AR = 0f,     AG = 0.898f,  AB = 1f;       // #00E5FF

    public PauseScreen(MainGame game, GameScreen gameScreen) {
        this.game       = game;
        this.gameScreen = gameScreen;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        buildStage();

        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    resume();
                    return true;
                }
                return false;
            }
        }));
    }

    // -----------------------------------------------------------------------
    private void playSfx(String path) {
        if (game.sfxEnabled && game.manager.isLoaded(path, Sound.class))
            game.manager.get(path, Sound.class).play(1f);
    }

    private void doResume() {
        playSfx(SFX_BACK);
        game.setScreen(gameScreen); // re-activates GameScreen.show(), which clears paused flag
    }

    private void buildStage() {
        // Resume
        addBtn(BTN_X, RESUME_Y, BTN_W, BTN_H, this::doResume);

        // Restart — new GameScreen, same arena
        addBtn(BTN_X, RESTART_Y, BTN_W, BTN_H, () -> {
            playSfx(SFX_CLICK);
            gameScreen.dispose();
            game.setScreen(new GameScreen(game, gameScreen.getArenaType()));
        });

        // Main Menu
        addBtn(BTN_X, MENU_Y, BTN_W, BTN_H, () -> {
            playSfx(SFX_CLICK);
            gameScreen.dispose();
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

        // Dark full-screen overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0f, 0f, 0f, 0.85f);
        sr.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        sr.end();

        game.batch.begin();

        // Title
        game.fontTitle.setColor(PR, PG, PB, 1f);
        layout.setText(game.fontTitle, "PAUSED");
        game.fontTitle.draw(game.batch, "PAUSED",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 680f);
        game.fontTitle.setColor(1f, 1f, 1f, 1f);

        // Subtitle
        game.fontSmall.setColor(AR, AG, AB, 0.7f);
        layout.setText(game.fontSmall, "GAME IS PAUSED");
        game.fontSmall.draw(game.batch, "GAME IS PAUSED",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 610f);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);

        game.batch.end();

        UiFactory.drawButton(sr, game.batch, game.fontBody, "RESUME",    BTN_X, RESUME_Y,  BTN_W, BTN_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, "RESTART",   BTN_X, RESTART_Y, BTN_W, BTN_H);
        UiFactory.drawButton(sr, game.batch, game.fontBody, "MAIN MENU", BTN_X, MENU_Y,    BTN_W, BTN_H);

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
