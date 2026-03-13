package com.asocity.laserdodge301276;

public class Constants {

    // World dimensions
    public static final float WORLD_WIDTH  = 480f;
    public static final float WORLD_HEIGHT = 854f;

    // Player
    public static final float PLAYER_SIZE        = 48f;
    public static final float PLAYER_DASH_DISTANCE = 120f;
    public static final float PLAYER_DASH_DURATION = 0.15f;
    public static final float PLAYER_SPAWN_X     = WORLD_WIDTH  / 2f;
    public static final float PLAYER_SPAWN_Y     = WORLD_HEIGHT / 2f;

    // Laser
    public static final float LASER_WIDTH         = 8f;
    public static final float LASER_WARN_DURATION = 0.6f;   // seconds before laser fires
    public static final float LASER_ACTIVE_DURATION = 0.35f; // seconds laser stays on
    public static final float LASER_INTERVAL_EASY   = 2.0f;  // seconds between spawns
    public static final float LASER_INTERVAL_NORMAL = 1.4f;
    public static final float LASER_INTERVAL_HARD   = 0.9f;
    public static final float LASER_SPEED_EASY      = 250f;
    public static final float LASER_SPEED_NORMAL    = 350f;
    public static final float LASER_SPEED_HARD      = 500f;

    // Scoring
    public static final int   SCORE_PER_SECOND     = 10;
    public static final int   ENERGY_PER_SECOND    = 1;   // currency earned per second survived

    // HUD
    public static final float HUD_PADDING          = 16f;
    public static final float HUD_FONT_SIZE_LABEL  = 18f;
    public static final float HUD_FONT_SIZE_VALUE  = 28f;

    // UI sizes
    public static final float BTN_WIDTH_PRIMARY    = 240f;
    public static final float BTN_HEIGHT_PRIMARY   = 70f;
    public static final float BTN_WIDTH_SECONDARY  = 200f;
    public static final float BTN_HEIGHT_SECONDARY = 60f;
    public static final float BTN_WIDTH_ROUND      = 60f;
    public static final float BTN_HEIGHT_ROUND     = 60f;

    // Font sizes
    public static final int FONT_SIZE_TITLE        = 48;
    public static final int FONT_SIZE_BODY         = 28;
    public static final int FONT_SIZE_SMALL        = 20;
    public static final int FONT_SIZE_SCORE        = 56;

    // Shop — power-up prices
    public static final int PRICE_SHIELD           = 20;
    public static final int PRICE_MAGNET           = 30;
    public static final int PRICE_DOUBLE_SCORE     = 50;

    // Shop — skin prices
    public static final int PRICE_SKIN_1           = 0;    // default — free
    public static final int PRICE_SKIN_2           = 100;
    public static final int PRICE_SKIN_3           = 150;

    // Power-up durations (seconds)
    public static final float SHIELD_DURATION      = 5f;
    public static final float MAGNET_DURATION      = 10f;
    public static final float DOUBLE_SCORE_DURATION = Float.MAX_VALUE; // lasts one full run

    // Difficulty levels
    public static final int DIFFICULTY_EASY        = 0;
    public static final int DIFFICULTY_NORMAL      = 1;
    public static final int DIFFICULTY_HARD        = 2;

    // Leaderboard
    public static final int LEADERBOARD_MAX_ENTRIES = 10;

    // SharedPreferences keys
    public static final String PREFS_NAME          = "GamePrefs";
    public static final String PREF_MUSIC          = "musicEnabled";
    public static final String PREF_SFX            = "sfxEnabled";
    public static final String PREF_HIGH_SCORE     = "highScore";
    public static final String PREF_ENERGY         = "energy";
    public static final String PREF_SKIN           = "selectedSkin";
    public static final String PREF_DIFFICULTY     = "difficulty";
    public static final String PREF_SHIELD_OWNED   = "shieldOwned";
    public static final String PREF_MAGNET_OWNED   = "magnetOwned";
    public static final String PREF_DOUBLE_OWNED   = "doubleOwned";
    public static final String PREF_SHIELD_ACTIVE  = "shieldActive";
    public static final String PREF_MAGNET_ACTIVE  = "magnetActive";
    public static final String PREF_DOUBLE_ACTIVE  = "doubleActive";
    public static final String PREF_SCORE_PREFIX   = "score_";

    // Arenas
    public static final int ARENA_LAB              = 0;
    public static final int ARENA_SPACE_STATION    = 1;
    public static final int ARENA_CYBER_GRID       = 2;
}
