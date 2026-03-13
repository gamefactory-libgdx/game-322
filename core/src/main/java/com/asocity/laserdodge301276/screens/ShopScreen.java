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

public class ShopScreen implements Screen {

    private final MainGame           game;
    private final OrthographicCamera camera;
    private final StretchViewport    viewport;
    private final Stage              stage;
    private final ShapeRenderer      sr;
    private final GlyphLayout        layout = new GlyphLayout();
    private final Preferences        prefs;

    private static final String BG_PATH   = "ui/shop.png";
    private static final String SFX_CLICK = "sounds/sfx/sfx_button_click.ogg";
    private static final String SFX_BACK  = "sounds/sfx/sfx_button_back.ogg";
    private static final String SFX_BUY   = "sounds/sfx/sfx_power_up.ogg";
    private static final String SFX_ERROR = "sounds/sfx/sfx_error.ogg";

    // Colors
    private static final float PR = 1.000f, PG = 0.0902f, PB = 0.2667f; // #FF1744
    private static final float AR = 0f,     AG = 0.898f,  AB = 1f;       // #00E5FF
    private static final float GR = 0f,     GG = 0.85f,   GB = 0.2f;     // green

    // Layout constants
    private static final float ITEM_BTN_W = 130f;
    private static final float ITEM_BTN_H = 50f;
    private static final float ITEM_BTN_X = Constants.WORLD_WIDTH - ITEM_BTN_W - 20f;

    // Row y-positions (bottom of each row button)
    private static final float ROW_SHIELD  = 620f;
    private static final float ROW_MAGNET  = 540f;
    private static final float ROW_DOUBLE  = 460f;
    private static final float ROW_SKIN0   = 350f;
    private static final float ROW_SKIN1   = 270f;
    private static final float ROW_SKIN2   = 190f;

    private static final float BACK_W = Constants.BTN_WIDTH_SECONDARY;
    private static final float BACK_H = Constants.BTN_HEIGHT_SECONDARY;
    private static final float BACK_X = (Constants.WORLD_WIDTH - BACK_W) * 0.5f;
    private static final float BACK_Y = 60f;

    private int energyBalance;

    public ShopScreen(MainGame game) {
        this.game  = game;
        this.prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        energyBalance = prefs.getInteger(Constants.PREF_ENERGY, 0);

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
    private void playSfx(String path) {
        if (game.sfxEnabled && game.manager.isLoaded(path, Sound.class))
            game.manager.get(path, Sound.class).play(1f);
    }

    private void refreshBalance() {
        energyBalance = prefs.getInteger(Constants.PREF_ENERGY, 0);
    }

    // -----------------------------------------------------------------------
    private void buildStage() {
        // --- Power-up buttons ---
        // Shield
        addItemBtn(ITEM_BTN_X, ROW_SHIELD, ITEM_BTN_W, ITEM_BTN_H, () -> handlePowerUp(
                Constants.PREF_SHIELD_OWNED, Constants.PREF_SHIELD_ACTIVE, Constants.PRICE_SHIELD));

        // Magnet
        addItemBtn(ITEM_BTN_X, ROW_MAGNET, ITEM_BTN_W, ITEM_BTN_H, () -> handlePowerUp(
                Constants.PREF_MAGNET_OWNED, Constants.PREF_MAGNET_ACTIVE, Constants.PRICE_MAGNET));

        // Double Score
        addItemBtn(ITEM_BTN_X, ROW_DOUBLE, ITEM_BTN_W, ITEM_BTN_H, () -> handlePowerUp(
                Constants.PREF_DOUBLE_OWNED, Constants.PREF_DOUBLE_ACTIVE, Constants.PRICE_DOUBLE_SCORE));

        // --- Skin buttons ---
        // Skin 0 — always owned/free, just equip
        addItemBtn(ITEM_BTN_X, ROW_SKIN0, ITEM_BTN_W, ITEM_BTN_H, () -> equipSkin(0));
        // Skin 1
        addItemBtn(ITEM_BTN_X, ROW_SKIN1, ITEM_BTN_W, ITEM_BTN_H, () -> handleSkin(1, Constants.PRICE_SKIN_2));
        // Skin 2
        addItemBtn(ITEM_BTN_X, ROW_SKIN2, ITEM_BTN_W, ITEM_BTN_H, () -> handleSkin(2, Constants.PRICE_SKIN_3));

        // Back button
        addItemBtn(BACK_X, BACK_Y, BACK_W, BACK_H, () -> {
            playSfx(SFX_BACK);
            game.setScreen(new MainMenuScreen(game));
        });
    }

    private void addItemBtn(float x, float y, float w, float h, Runnable action) {
        Actor a = new Actor();
        a.setBounds(x, y, w, h);
        a.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float cx, float cy) { action.run(); }
        });
        stage.addActor(a);
    }

    // -----------------------------------------------------------------------
    private void handlePowerUp(String ownedKey, String activeKey, int price) {
        refreshBalance();
        boolean owned  = prefs.getBoolean(ownedKey,  false);
        boolean active = prefs.getBoolean(activeKey, false);

        if (!owned) {
            if (energyBalance >= price) {
                prefs.putBoolean(ownedKey,  true);
                prefs.putBoolean(activeKey, true);
                prefs.putInteger(Constants.PREF_ENERGY, energyBalance - price);
                prefs.flush();
                refreshBalance();
                playSfx(SFX_BUY);
            } else {
                playSfx(SFX_ERROR);
            }
        } else if (!active) {
            // Already owned, activate for next run
            prefs.putBoolean(activeKey, true);
            prefs.flush();
            playSfx(SFX_BUY);
        }
        // If already active — do nothing
    }

    private void handleSkin(int skinIndex, int price) {
        refreshBalance();
        String ownedKey = "skin_owned_" + skinIndex;
        boolean owned = skinIndex == 0 || prefs.getBoolean(ownedKey, false);
        int currentSkin = prefs.getInteger(Constants.PREF_SKIN, 0);

        if (!owned) {
            if (energyBalance >= price) {
                prefs.putBoolean(ownedKey, true);
                prefs.putInteger(Constants.PREF_ENERGY, energyBalance - price);
                prefs.putInteger(Constants.PREF_SKIN, skinIndex);
                prefs.flush();
                refreshBalance();
                playSfx(SFX_BUY);
            } else {
                playSfx(SFX_ERROR);
            }
        } else if (currentSkin != skinIndex) {
            equipSkin(skinIndex);
        }
    }

    private void equipSkin(int skinIndex) {
        prefs.putInteger(Constants.PREF_SKIN, skinIndex);
        prefs.flush();
        playSfx(SFX_CLICK);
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
        layout.setText(game.fontTitle, "SHOP");
        game.fontTitle.draw(game.batch, "SHOP",
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 815f);
        game.fontTitle.setColor(1f, 1f, 1f, 1f);

        // Energy balance
        refreshBalance();
        String balStr = "ENERGY: " + energyBalance;
        game.fontBody.setColor(AR, AG, AB, 1f);
        layout.setText(game.fontBody, balStr);
        game.fontBody.draw(game.batch, balStr,
                (Constants.WORLD_WIDTH - layout.width) * 0.5f, 758f);
        game.fontBody.setColor(1f, 1f, 1f, 1f);

        // Section header — Power-ups
        game.fontSmall.setColor(PR, PG, PB, 0.85f);
        game.fontSmall.draw(game.batch, "--- POWER-UPS ---", 30f, 700f);

        // Section header — Skins
        game.fontSmall.draw(game.batch, "--- SKINS ---", 30f, 410f);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);

        // Draw power-up rows
        drawPowerUpRow(ROW_SHIELD, "SHIELD",       "5s INVINCIBILITY",
                Constants.PRICE_SHIELD, Constants.PREF_SHIELD_OWNED, Constants.PREF_SHIELD_ACTIVE);
        drawPowerUpRow(ROW_MAGNET, "ENERGY MAGNET","2x ENERGY FOR 10s",
                Constants.PRICE_MAGNET, Constants.PREF_MAGNET_OWNED, Constants.PREF_MAGNET_ACTIVE);
        drawPowerUpRow(ROW_DOUBLE, "DOUBLE SCORE", "2x SCORE THIS RUN",
                Constants.PRICE_DOUBLE_SCORE, Constants.PREF_DOUBLE_OWNED, Constants.PREF_DOUBLE_ACTIVE);

        // Draw skin rows
        int currentSkin = prefs.getInteger(Constants.PREF_SKIN, 0);
        drawSkinRow(ROW_SKIN0, "SKIN: COBALT",    0, 0,                 currentSkin, 0);
        drawSkinRow(ROW_SKIN1, "SKIN: PHANTOM",   1, Constants.PRICE_SKIN_2, currentSkin, 1);
        drawSkinRow(ROW_SKIN2, "SKIN: SPECTRE",   2, Constants.PRICE_SKIN_3, currentSkin, 2);

        game.batch.end();

        // Button borders
        drawItemBtnBorder(ITEM_BTN_X, ROW_SHIELD, ITEM_BTN_W, ITEM_BTN_H,
                getPowerUpLabel(Constants.PREF_SHIELD_OWNED, Constants.PREF_SHIELD_ACTIVE, Constants.PRICE_SHIELD));
        drawItemBtnBorder(ITEM_BTN_X, ROW_MAGNET, ITEM_BTN_W, ITEM_BTN_H,
                getPowerUpLabel(Constants.PREF_MAGNET_OWNED, Constants.PREF_MAGNET_ACTIVE, Constants.PRICE_MAGNET));
        drawItemBtnBorder(ITEM_BTN_X, ROW_DOUBLE, ITEM_BTN_W, ITEM_BTN_H,
                getPowerUpLabel(Constants.PREF_DOUBLE_OWNED, Constants.PREF_DOUBLE_ACTIVE, Constants.PRICE_DOUBLE_SCORE));

        int cs = prefs.getInteger(Constants.PREF_SKIN, 0);
        drawItemBtnBorder(ITEM_BTN_X, ROW_SKIN0, ITEM_BTN_W, ITEM_BTN_H, cs == 0 ? "EQUIPPED" : "EQUIP");
        drawItemBtnBorder(ITEM_BTN_X, ROW_SKIN1, ITEM_BTN_W, ITEM_BTN_H,
                getSkinLabel(1, Constants.PRICE_SKIN_2, cs));
        drawItemBtnBorder(ITEM_BTN_X, ROW_SKIN2, ITEM_BTN_W, ITEM_BTN_H,
                getSkinLabel(2, Constants.PRICE_SKIN_3, cs));

        UiFactory.drawButton(sr, game.batch, game.fontBody, "BACK", BACK_X, BACK_Y, BACK_W, BACK_H);

        stage.act(delta);
        stage.draw();
    }

    private void drawPowerUpRow(float rowY, String name, String desc,
                                 int price, String ownedKey, String activeKey) {
        game.fontBody.setColor(1f, 1f, 1f, 1f);
        game.fontBody.draw(game.batch, name, 20f, rowY + ITEM_BTN_H - 4f);

        game.fontSmall.setColor(AR, AG, AB, 0.75f);
        game.fontSmall.draw(game.batch, desc, 20f, rowY + 12f);

        boolean owned  = prefs.getBoolean(ownedKey,  false);
        boolean active = prefs.getBoolean(activeKey, false);
        String costStr;
        if (!owned) {
            costStr = price + "E";
            game.fontSmall.setColor(0.9f, 0.75f, 0f, 1f);
        } else if (active) {
            costStr = "ACTIVE";
            game.fontSmall.setColor(GR, GG, GB, 1f);
        } else {
            costStr = "READY";
            game.fontSmall.setColor(AR, AG, AB, 1f);
        }
        game.fontSmall.draw(game.batch, costStr, 240f, rowY + ITEM_BTN_H - 4f);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);
    }

    private void drawSkinRow(float rowY, String name, int skinIndex, int price,
                              int currentSkin, int targetSkin) {
        game.fontBody.setColor(1f, 1f, 1f, 1f);
        game.fontBody.draw(game.batch, name, 20f, rowY + ITEM_BTN_H - 4f);

        String ownedKey = "skin_owned_" + skinIndex;
        boolean owned = skinIndex == 0 || prefs.getBoolean(ownedKey, false);
        String sub;
        if (currentSkin == skinIndex) {
            sub = "EQUIPPED";
            game.fontSmall.setColor(GR, GG, GB, 1f);
        } else if (owned) {
            sub = "OWNED";
            game.fontSmall.setColor(AR, AG, AB, 0.8f);
        } else {
            sub = price + "E";
            game.fontSmall.setColor(0.9f, 0.75f, 0f, 1f);
        }
        game.fontSmall.draw(game.batch, sub, 20f, rowY + 12f);
        game.fontSmall.setColor(1f, 1f, 1f, 1f);

        // Skin preview thumbnail (small sprite)
        String[] skinPaths = {
            "sprites/SideBlasterOGApre1.png",
            "sprites/SideBlasterOGApre2.png",
            "sprites/SideBlasterOGApre3.png"
        };
        if (skinIndex < skinPaths.length && game.manager.isLoaded(skinPaths[skinIndex], Texture.class)) {
            game.batch.draw(game.manager.get(skinPaths[skinIndex], Texture.class),
                            220f, rowY + 4f, 40f, 40f);
        }
    }

    private void drawItemBtnBorder(float x, float y, float w, float h, String label) {
        UiFactory.drawButton(sr, game.batch, game.fontSmall, label, x, y, w, h);
    }

    private String getPowerUpLabel(String ownedKey, String activeKey, int price) {
        boolean owned  = prefs.getBoolean(ownedKey,  false);
        boolean active = prefs.getBoolean(activeKey, false);
        if (!owned) return "BUY " + price + "E";
        if (active) return "ACTIVE";
        return "ACTIVATE";
    }

    private String getSkinLabel(int skinIndex, int price, int currentSkin) {
        String ownedKey = "skin_owned_" + skinIndex;
        boolean owned = prefs.getBoolean(ownedKey, false);
        if (!owned) return "BUY " + price + "E";
        if (currentSkin == skinIndex) return "EQUIPPED";
        return "EQUIP";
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
