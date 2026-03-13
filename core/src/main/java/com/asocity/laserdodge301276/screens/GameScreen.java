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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.asocity.laserdodge301276.Constants;
import com.asocity.laserdodge301276.MainGame;
import com.asocity.laserdodge301276.UiFactory;

public class GameScreen implements Screen {

    // -----------------------------------------------------------------------
    // Laser inner class
    // -----------------------------------------------------------------------
    private static class Laser {
        static final int TYPE_H    = 0;  // horizontal line
        static final int TYPE_V    = 1;  // vertical line
        static final int PHASE_WARN   = 0;
        static final int PHASE_ACTIVE = 1;

        int   type;
        float pos;    // y-coordinate for horizontal, x-coordinate for vertical
        int   phase;
        float timer;

        Laser(int type, float pos) {
            this.type  = type;
            this.pos   = pos;
            this.phase = PHASE_WARN;
            this.timer = 0f;
        }

        Rectangle getRect() {
            float hw = Constants.LASER_WIDTH * 0.5f;
            if (type == TYPE_H)
                return new Rectangle(0, pos - hw, Constants.WORLD_WIDTH, Constants.LASER_WIDTH);
            else
                return new Rectangle(pos - hw, 0, Constants.LASER_WIDTH, Constants.WORLD_HEIGHT);
        }
    }

    // -----------------------------------------------------------------------
    // Fields
    // -----------------------------------------------------------------------
    private final MainGame           game;
    private final int                arenaType;
    private final OrthographicCamera camera;
    private final StretchViewport    viewport;
    private final Stage              stage;
    private final ShapeRenderer      sr;
    private final GlyphLayout        layout = new GlyphLayout();

    // Gameplay state
    private float   survivalTime = 0f;
    private int     score        = 0;
    private int     energyEarned = 0;
    private boolean gameOver     = false;
    private boolean paused       = false;

    // Player
    private float   px, py;           // current position (center)
    private float   dashTargetX, dashTargetY;
    private float   dashProgress = 1f; // 1.0 = not dashing
    private boolean shielded     = false;
    private float   shieldTimer  = 0f;
    private boolean magnetActive = false;
    private float   magnetTimer  = 0f;
    private boolean doubleScore  = false;

    // Lasers
    private final Array<Laser> lasers    = new Array<>();
    private float               spawnTimer = 0f;
    private float               laserInterval;
    private int                 difficulty;

    // Touch swipe tracking
    private float   touchStartX, touchStartY;
    private boolean isTouching = false;
    private static final float SWIPE_MIN_DIST = 40f;

    // Game-over tap-to-continue
    private float gameOverTimer = 0f;
    private static final float GAME_OVER_DELAY = 1.0f;

    // Hint text fade
    private float   hintTimer  = 0f;
    private static final float HINT_DURATION = 4f;

    // Skin
    private Texture playerTexture;

    // Asset paths
    private static final String SFX_CLICK    = "sounds/sfx/sfx_button_click.ogg";
    private static final String SFX_JUMP     = "sounds/sfx/sfx_jump.ogg";
    private static final String SFX_HIT      = "sounds/sfx/sfx_hit.ogg";
    private static final String SFX_GAME_OVER= "sounds/sfx/sfx_game_over.ogg";
    private static final String SFX_LASER    = "sounds/sfx/sfx_laser.ogg";
    private static final String SFX_POWER_UP = "sounds/sfx/sfx_power_up.ogg";

    // Pause button area
    private static final float PAUSE_X = 410f;
    private static final float PAUSE_Y = 790f;
    private static final float PAUSE_W = 60f;
    private static final float PAUSE_H = 50f;

    // Colors
    private static final float PR = 1.000f, PG = 0.0902f, PB = 0.2667f; // #FF1744
    private static final float AR = 0f,     AG = 0.898f,  AB = 1f;       // #00E5FF

    // InputMultiplexer reference for re-use on show()
    private InputMultiplexer multiplexer;

    public GameScreen(MainGame game, int arenaType) {
        this.game      = game;
        this.arenaType = arenaType;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);
        stage    = new Stage(viewport, game.batch);
        sr       = new ShapeRenderer();

        // Read settings
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);
        difficulty        = prefs.getInteger(Constants.PREF_DIFFICULTY, Constants.DIFFICULTY_NORMAL);

        // Consume power-ups queued for this run
        if (prefs.getBoolean(Constants.PREF_SHIELD_ACTIVE, false)) {
            shielded   = true;
            shieldTimer = Constants.SHIELD_DURATION;
            prefs.putBoolean(Constants.PREF_SHIELD_ACTIVE, false);
        }
        if (prefs.getBoolean(Constants.PREF_MAGNET_ACTIVE, false)) {
            magnetActive = true;
            magnetTimer  = Constants.MAGNET_DURATION;
            prefs.putBoolean(Constants.PREF_MAGNET_ACTIVE, false);
            playSfx(SFX_POWER_UP);
        }
        if (prefs.getBoolean(Constants.PREF_DOUBLE_ACTIVE, false)) {
            doubleScore = true;
            prefs.putBoolean(Constants.PREF_DOUBLE_ACTIVE, false);
        }
        prefs.flush();

        // Laser interval based on difficulty
        switch (difficulty) {
            case Constants.DIFFICULTY_EASY:   laserInterval = Constants.LASER_INTERVAL_EASY;   break;
            case Constants.DIFFICULTY_HARD:   laserInterval = Constants.LASER_INTERVAL_HARD;   break;
            default:                          laserInterval = Constants.LASER_INTERVAL_NORMAL;  break;
        }

        // Player start position
        px = Constants.PLAYER_SPAWN_X;
        py = Constants.PLAYER_SPAWN_Y;
        dashTargetX = px;
        dashTargetY = py;

        // Load skin
        int skin = prefs.getInteger(Constants.PREF_SKIN, 0);
        String[] skinPaths = {
            "sprites/SideBlasterOGApre1.png",
            "sprites/SideBlasterOGApre2.png",
            "sprites/SideBlasterOGApre3.png"
        };
        skin = MathUtils.clamp(skin, 0, skinPaths.length - 1);
        playerTexture = game.manager.get(skinPaths[skin], Texture.class);

        game.playMusic("sounds/music/music_gameplay.ogg");
        buildStage();
        setupInput();
    }

    // -----------------------------------------------------------------------
    private void setupInput() {
        InputAdapter touchAdapter = new InputAdapter() {
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (pointer == 0) {
                    touchStartX = screenX;
                    touchStartY = screenY;
                    isTouching  = true;
                }
                return false;
            }

            @Override
            public boolean touchUp(int screenX, int screenY, int pointer, int button) {
                if (pointer == 0) {
                    if (gameOver && gameOverTimer >= GAME_OVER_DELAY) {
                        navigateToGameOver();
                        return true;
                    }
                    if (!paused && !gameOver && isTouching) {
                        float dx   = screenX - touchStartX;
                        float dy   = screenY - touchStartY;
                        float dist = (float) Math.sqrt(dx * dx + dy * dy);
                        if (dist >= SWIPE_MIN_DIST) {
                            // Negate dy: screen Y increases downward, world Y increases upward
                            initiateDash(dx / dist, -dy / dist);
                        }
                    }
                    isTouching = false;
                }
                return false;
            }
        };

        InputAdapter backAdapter = new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK || keycode == Input.Keys.ESCAPE) {
                    if (!gameOver) {
                        paused = true;
                        game.setScreen(new PauseScreen(game, GameScreen.this));
                    } else {
                        game.setScreen(new MainMenuScreen(game));
                    }
                    return true;
                }
                return false;
            }
        };

        multiplexer = new InputMultiplexer(stage, touchAdapter, backAdapter);
        Gdx.input.setInputProcessor(multiplexer);
    }

    private void buildStage() {
        Actor pauseBtn = new Actor();
        pauseBtn.setBounds(PAUSE_X, PAUSE_Y, PAUSE_W, PAUSE_H);
        pauseBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float cx, float cy) {
                if (!gameOver) {
                    playSfx(SFX_CLICK);
                    paused = true;
                    game.setScreen(new PauseScreen(game, GameScreen.this));
                }
            }
        });
        stage.addActor(pauseBtn);
    }

    // -----------------------------------------------------------------------
    private void initiateDash(float dirX, float dirY) {
        if (dashProgress < 1f) return; // already dashing
        float tx = px + dirX * Constants.PLAYER_DASH_DISTANCE;
        float ty = py + dirY * Constants.PLAYER_DASH_DISTANCE;
        float half = Constants.PLAYER_SIZE * 0.5f;
        tx = MathUtils.clamp(tx, half, Constants.WORLD_WIDTH  - half);
        ty = MathUtils.clamp(ty, half, Constants.WORLD_HEIGHT - half);
        dashTargetX  = tx;
        dashTargetY  = ty;
        dashProgress = 0f;
        playSfx(SFX_JUMP);
    }

    private void update(float delta) {
        if (paused || gameOver) return;

        survivalTime += delta;
        hintTimer    += delta;

        // Score and energy
        int mult    = doubleScore ? 2 : 1;
        int engMult = magnetActive ? 2 : 1;
        score        = (int)(survivalTime * Constants.SCORE_PER_SECOND)  * mult;
        energyEarned = (int)(survivalTime * Constants.ENERGY_PER_SECOND) * engMult;

        // Power-up timers
        if (shielded) {
            shieldTimer -= delta;
            if (shieldTimer <= 0f) shielded = false;
        }
        if (magnetActive) {
            magnetTimer -= delta;
            if (magnetTimer <= 0f) magnetActive = false;
        }

        // Player dash interpolation
        if (dashProgress < 1f) {
            dashProgress = Math.min(1f, dashProgress + delta / Constants.PLAYER_DASH_DURATION);
            float t = MathUtils.clamp(dashProgress, 0f, 1f);
            px = lerp(px, dashTargetX, t);
            py = lerp(py, dashTargetY, t);
        }

        // Laser spawning
        spawnTimer += delta;
        float currentInterval = laserInterval;
        // Difficulty scales interval down slightly as time passes
        currentInterval = Math.max(currentInterval * 0.85f, currentInterval - survivalTime * 0.01f);
        if (spawnTimer >= currentInterval) {
            spawnTimer = 0f;
            spawnLaser();
            // Hard difficulty spawns a second laser slightly offset
            if (difficulty == Constants.DIFFICULTY_HARD && survivalTime > 5f) {
                spawnLaser();
            }
        }

        // Update lasers
        Array<Laser> toRemove = new Array<>();
        for (Laser laser : lasers) {
            laser.timer += delta;
            if (laser.phase == Laser.PHASE_WARN && laser.timer >= Constants.LASER_WARN_DURATION) {
                laser.phase = Laser.PHASE_ACTIVE;
                laser.timer = 0f;
                playSfx(SFX_LASER);
            } else if (laser.phase == Laser.PHASE_ACTIVE && laser.timer >= Constants.LASER_ACTIVE_DURATION) {
                toRemove.add(laser);
            }
        }
        lasers.removeAll(toRemove, true);

        // Collision detection
        if (!shielded) {
            float hw = Constants.PLAYER_SIZE * 0.35f; // slightly smaller hitbox for fairness
            Rectangle playerRect = new Rectangle(px - hw, py - hw, hw * 2f, hw * 2f);
            for (Laser laser : lasers) {
                if (laser.phase == Laser.PHASE_ACTIVE) {
                    if (playerRect.overlaps(laser.getRect())) {
                        triggerGameOver();
                        return;
                    }
                }
            }
        }
    }

    private void spawnLaser() {
        // Random type: horizontal (0) or vertical (1)
        int type;
        // Cyber Grid gets more verticals, Lab gets more horizontals, Space Station is balanced
        if (arenaType == Constants.ARENA_CYBER_GRID) {
            type = MathUtils.randomBoolean(0.4f) ? Laser.TYPE_H : Laser.TYPE_V;
        } else if (arenaType == Constants.ARENA_LAB) {
            type = MathUtils.randomBoolean(0.6f) ? Laser.TYPE_H : Laser.TYPE_V;
        } else {
            type = MathUtils.randomBoolean(0.5f) ? Laser.TYPE_H : Laser.TYPE_V;
        }
        float margin = 80f;
        float pos;
        if (type == Laser.TYPE_H) {
            pos = MathUtils.random(margin, Constants.WORLD_HEIGHT - margin);
        } else {
            pos = MathUtils.random(margin, Constants.WORLD_WIDTH - margin);
        }
        lasers.add(new Laser(type, pos));
    }

    private void triggerGameOver() {
        if (gameOver) return;
        gameOver = true;
        gameOverTimer = 0f;
        playSfx(SFX_HIT);
        // Stop and play game over sound via sfx (short jingle)
        if (game.sfxEnabled && game.manager.isLoaded(SFX_GAME_OVER, Sound.class))
            game.manager.get(SFX_GAME_OVER, Sound.class).play(1f);
    }

    private void navigateToGameOver() {
        game.setScreen(new GameOverScreen(game, score, energyEarned));
    }

    private float lerp(float from, float to, float t) {
        return from + (to - from) * smoothStep(t);
    }

    private float smoothStep(float t) {
        return t * t * (3f - 2f * t);
    }

    // -----------------------------------------------------------------------
    @Override
    public void render(float delta) {
        update(delta);

        if (gameOver) gameOverTimer += delta;

        Gdx.gl.glClearColor(0.039f, 0.039f, 0.039f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        sr.setProjectionMatrix(camera.combined);

        // --- 1. Draw background ---
        String bgPath = getBgPath();
        game.batch.begin();
        if (game.manager.isLoaded(bgPath, Texture.class))
            game.batch.draw(game.manager.get(bgPath, Texture.class),
                            0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // --- 2. Draw warn lines ---
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (Laser laser : lasers) {
            if (laser.phase == Laser.PHASE_WARN) {
                float alpha = 0.3f + 0.4f * (laser.timer / Constants.LASER_WARN_DURATION);
                sr.setColor(AR, AG, AB, alpha);
                float hw = 1.5f;
                if (laser.type == Laser.TYPE_H)
                    sr.rect(0, laser.pos - hw, Constants.WORLD_WIDTH, hw * 2f);
                else
                    sr.rect(laser.pos - hw, 0, hw * 2f, Constants.WORLD_HEIGHT);
            }
        }
        sr.end();

        // --- 3. Draw active lasers ---
        Gdx.gl.glEnable(GL20.GL_BLEND);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        for (Laser laser : lasers) {
            if (laser.phase == Laser.PHASE_ACTIVE) {
                float alpha = 1f - (laser.timer / Constants.LASER_ACTIVE_DURATION) * 0.3f;
                // Glow pass (wider, translucent)
                sr.setColor(PR, PG, PB, 0.25f * alpha);
                float glow = Constants.LASER_WIDTH * 2f;
                if (laser.type == Laser.TYPE_H)
                    sr.rect(0, laser.pos - glow * 0.5f, Constants.WORLD_WIDTH, glow);
                else
                    sr.rect(laser.pos - glow * 0.5f, 0, glow, Constants.WORLD_HEIGHT);
                // Core laser
                sr.setColor(PR, PG, PB, alpha);
                float hw = Constants.LASER_WIDTH * 0.5f;
                if (laser.type == Laser.TYPE_H)
                    sr.rect(0, laser.pos - hw, Constants.WORLD_WIDTH, Constants.LASER_WIDTH);
                else
                    sr.rect(laser.pos - hw, 0, Constants.LASER_WIDTH, Constants.WORLD_HEIGHT);
            }
        }
        sr.end();

        // --- 4. Draw shield halo ---
        if (shielded) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            float pulseAlpha = 0.4f + 0.3f * (float) Math.sin(survivalTime * 8f);
            sr.begin(ShapeRenderer.ShapeType.Line);
            Gdx.gl20.glLineWidth(3f);
            sr.setColor(AR, AG, AB, pulseAlpha);
            int segments = 32;
            float radius = Constants.PLAYER_SIZE * 0.9f;
            float prevX = px + radius, prevY = py;
            for (int i = 1; i <= segments; i++) {
                float angle = (float)(i * 2 * Math.PI / segments);
                float nx = px + (float)Math.cos(angle) * radius;
                float ny = py + (float)Math.sin(angle) * radius;
                sr.line(prevX, prevY, nx, ny);
                prevX = nx; prevY = ny;
            }
            sr.end();
            Gdx.gl20.glLineWidth(1f);
        }

        // --- 5. Draw player sprite ---
        game.batch.begin();
        float half = Constants.PLAYER_SIZE * 0.5f;
        game.batch.draw(playerTexture,
                        px - half, py - half,
                        Constants.PLAYER_SIZE, Constants.PLAYER_SIZE);

        // --- 6. HUD ---
        // Score (top-left)
        game.fontSmall.setColor(AR, AG, AB, 1f);
        game.fontSmall.draw(game.batch, "SCORE", Constants.HUD_PADDING, Constants.WORLD_HEIGHT - Constants.HUD_PADDING);

        game.fontBody.setColor(AR, AG, AB, 1f);
        game.fontBody.draw(game.batch, String.valueOf(score),
                Constants.HUD_PADDING, Constants.WORLD_HEIGHT - Constants.HUD_PADDING - 28f);

        // Energy (top-right area)
        String energyStr = "ENERGY " + energyEarned;
        game.fontSmall.setColor(0f, 0.898f, 1f, 0.85f);
        layout.setText(game.fontSmall, energyStr);
        game.fontSmall.draw(game.batch, energyStr,
                Constants.WORLD_WIDTH - layout.width - Constants.HUD_PADDING,
                Constants.WORLD_HEIGHT - Constants.HUD_PADDING);

        // Hint text
        if (hintTimer < HINT_DURATION) {
            float alpha = 1f - (hintTimer / HINT_DURATION);
            game.fontSmall.setColor(AR, AG, AB, alpha);
            String hint = "SWIPE TO DODGE";
            layout.setText(game.fontSmall, hint);
            game.fontSmall.draw(game.batch, hint,
                    (Constants.WORLD_WIDTH - layout.width) * 0.5f, 80f);
        }

        // Shield timer indicator
        if (shielded) {
            game.fontSmall.setColor(AR, AG, AB, 1f);
            String shieldStr = "SHIELD " + (int)(shieldTimer + 1) + "s";
            layout.setText(game.fontSmall, shieldStr);
            game.fontSmall.draw(game.batch, shieldStr,
                    (Constants.WORLD_WIDTH - layout.width) * 0.5f,
                    Constants.WORLD_HEIGHT - Constants.HUD_PADDING);
        }

        game.fontSmall.setColor(1f, 1f, 1f, 1f);
        game.fontBody.setColor(1f, 1f, 1f, 1f);

        // Game over overlay
        if (gameOver) {
            game.batch.end();

            // Dim overlay
            Gdx.gl.glEnable(GL20.GL_BLEND);
            sr.begin(ShapeRenderer.ShapeType.Filled);
            sr.setColor(0f, 0f, 0f, 0.55f);
            sr.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
            sr.end();

            game.batch.begin();
            game.fontTitle.setColor(PR, PG, PB, 1f);
            layout.setText(game.fontTitle, "DEAD");
            game.fontTitle.draw(game.batch, "DEAD",
                    (Constants.WORLD_WIDTH - layout.width) * 0.5f, 500f);
            game.fontTitle.setColor(1f, 1f, 1f, 1f);

            if (gameOverTimer >= GAME_OVER_DELAY) {
                float blink = ((int)(gameOverTimer * 2f) % 2 == 0) ? 1f : 0.4f;
                game.fontSmall.setColor(AR, AG, AB, blink);
                String tap = "TAP TO CONTINUE";
                layout.setText(game.fontSmall, tap);
                game.fontSmall.draw(game.batch, tap,
                        (Constants.WORLD_WIDTH - layout.width) * 0.5f, 380f);
                game.fontSmall.setColor(1f, 1f, 1f, 1f);
            }
        }

        game.batch.end();

        // Pause button border (neon glow)
        UiFactory.drawButton(sr, game.batch, game.fontSmall, "II",
                PAUSE_X, PAUSE_Y, PAUSE_W, PAUSE_H);

        stage.act(delta);
        stage.draw();
    }

    private String getBgPath() {
        switch (arenaType) {
            case Constants.ARENA_LAB:           return "backgrounds/bg_lab.png";
            case Constants.ARENA_SPACE_STATION: return "backgrounds/bg_space_station.png";
            case Constants.ARENA_CYBER_GRID:    return "backgrounds/bg_cyber_grid.png";
            default:                            return "backgrounds/bg_lab.png";
        }
    }

    private void playSfx(String path) {
        if (game.sfxEnabled && game.manager.isLoaded(path, Sound.class))
            game.manager.get(path, Sound.class).play(1f);
    }

    // -----------------------------------------------------------------------
    // Screen lifecycle
    // -----------------------------------------------------------------------

    @Override
    public void show() {
        // Restore input when returning from PauseScreen
        Gdx.input.setInputProcessor(multiplexer);
        paused = false;
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void hide()    {}  // do NOT dispose — PauseScreen holds reference
    @Override public void pause()   {}
    @Override public void resume()  {}

    @Override
    public void dispose() {
        stage.dispose();
        sr.dispose();
    }

    // -----------------------------------------------------------------------
    // Accessors used by PauseScreen
    // -----------------------------------------------------------------------
    public int getArenaType() { return arenaType; }
}
