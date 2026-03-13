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

public class HowToPlayScreen implements Screen {

    private final MainGame           game;
    private final OrthographicCamera camera;
    private final StretchViewport    viewport;
    private final Stage              stage;
    private final ShapeRenderer      sr;
    private final GlyphLayout        layout = new GlyphLayout();

    private static final String BG_PATH   = "ui/how_to_play.png";
    private static final String SFX_BACK  = "sounds/sfx/sfx_button_back.ogg";

    // Panel layout
    private static final float PANEL_W  = 400f;
    private static final float PANEL_H  = 150f;
    private static final float PANEL_X  = (Constants.WORLD_WIDTH - PANEL_W) * 0.5f;
    private static final float PANEL_Y1 = 560f;  // Objective
    private static final float PANEL_Y2 = 390f;  // Swipe mechanic
    private static final float PANEL_Y3 = 220f;  // Scoring

    // Back button
    private static final float BTN_W = Constants.BTN_WIDTH_SECONDARY;
    private static final float BTN_H = Constants.BTN_HEIGHT_SECONDARY;
    private static final float BTN_X = (Constants.WORLD_WIDTH - BTN_W) * 0.5f;
    private static final float BTN_Y = 60f;

    // Colors
    private static final float PR = 1.000f, PG = 0.0902f, PB = 0.2667f; // #FF1744
    private static final float AR = 0f,     AG = 0.898f,  AB = 1f;       // #00E5FF

    // Instruction text arrays (split for multi-line rendering)
    private static final String[] PANEL1_LINES = {
        "YOU are at the CENTER.",
        "LASERS fire from all edges.",
        "SURVIVE as long as you can."
    };
    private static final String[] PANEL2_LINES = {
        "SWIPE your finger in any direction.",
        "Your character DASHES to dodge.",
        "React fast — lasers come in quick!"
    };
    private static final String[] PANEL3_LINES = {
        "Each second survived = " + Constants.SCORE_PER_SECOND + " points.",
        "Earn ENERGY to unlock cosmetics.",
        "Visit the SHOP from Arena Select."
    };

    public HowToPlayScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        game.playMusic("sounds/music/music_menu.ogg");
        buildStage();

        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    playSfx(SFX_BACK);
                    game.setScreen(new ArenaSelectScreen(game));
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

    private void buildStage() {
        Actor backBtn = new Actor();
        backBtn.setBounds(BTN_X, BTN_Y, BTN_W, BTN_H);
        backBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float cx, float cy) {
                playSfx(SFX_BACK);
                game.setScreen(new ArenaSelectScreen(game));
            }
        });
        stage.addActor(backBtn);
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
        layout.setText(game.fontTitle, "HOW TO PLAY");
        game.fontTitle.draw(game.batch, "HOW TO PLAY",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 800f);
        game.fontTitle.setColor(1f, 1f, 1f, 1f);

        // Panel headers
        drawPanelHeader("OBJECTIVE",    PANEL_X, PANEL_Y1 + PANEL_H - 20f);
        drawPanelHeader("HOW TO DODGE", PANEL_X, PANEL_Y2 + PANEL_H - 20f);
        drawPanelHeader("SCORING",      PANEL_X, PANEL_Y3 + PANEL_H - 20f);

        // Panel body text
        drawPanelLines(PANEL1_LINES, PANEL_X + 12f, PANEL_Y1 + PANEL_H - 54f);
        drawPanelLines(PANEL2_LINES, PANEL_X + 12f, PANEL_Y2 + PANEL_H - 54f);
        drawPanelLines(PANEL3_LINES, PANEL_X + 12f, PANEL_Y3 + PANEL_H - 54f);

        game.batch.end();

        // Panel borders
        drawPanelBorder(PANEL_X, PANEL_Y1, PANEL_W, PANEL_H);
        drawPanelBorder(PANEL_X, PANEL_Y2, PANEL_W, PANEL_H);
        drawPanelBorder(PANEL_X, PANEL_Y3, PANEL_W, PANEL_H);

        // Back button
        UiFactory.drawButton(sr, game.batch, game.fontBody, "BACK", BTN_X, BTN_Y, BTN_W, BTN_H);

        stage.act(delta);
        stage.draw();
    }

    private void drawPanelHeader(String text, float x, float y) {
        game.fontSmall.setColor(PR, PG, PB, 1f);
        game.fontSmall.draw(game.batch, text, x, y);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);
    }

    private void drawPanelLines(String[] lines, float x, float startY) {
        float lineSpacing = 30f;
        game.fontSmall.setColor(AR, AG, AB, 0.85f);
        for (int i = 0; i < lines.length; i++) {
            game.fontSmall.draw(game.batch, lines[i], x, startY - i * lineSpacing);
        }
        game.fontSmall.setColor(1f, 1f, 1f, 1f);
    }

    private void drawPanelBorder(float x, float y, float w, float h) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        sr.setColor(0.039f, 0.039f, 0.039f, 0.75f);
        sr.rect(x, y, w, h);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        Gdx.gl20.glLineWidth(2f);
        sr.setColor(PR, PG, PB, 0.7f);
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
