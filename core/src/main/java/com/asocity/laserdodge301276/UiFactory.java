package com.asocity.laserdodge301276;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Neon button factory.
 *
 * Style: transparent fill, 2px solid primary-colour border (#FF1744),
 * outer glow pass (same rect 4px wider at 30% alpha). Corner radius = 0.
 *
 * Callers must set projection matrices on both sr and batch before calling
 * drawButton, and must NOT have either active (begin called) at the call site.
 */
public final class UiFactory {

    // #FF1744
    private static final float PR = 1.000f, PG = 0.0902f, PB = 0.2667f;
    // Background fill colour (#0A0A0A)
    private static final float BR = 0.039f, BG = 0.039f, BB = 0.039f;

    private static final float GLOW_ALPHA  = 0.30f;
    private static final float GLOW_EXPAND = 4f;
    private static final float BORDER_W    = 2f;

    private static final GlyphLayout layout = new GlyphLayout();

    private UiFactory() {}

    /**
     * Draw a neon-style button centred on (x, y, w, h).
     *
     * @param sr    ShapeRenderer with projection matrix already set, NOT active
     * @param batch SpriteBatch  with projection matrix already set, NOT active
     * @param font  BitmapFont for the label
     * @param label button text
     * @param x     bottom-left x in world units
     * @param y     bottom-left y in world units
     * @param w     width
     * @param h     height
     */
    public static void drawButton(ShapeRenderer sr, SpriteBatch batch, BitmapFont font,
                                  String label, float x, float y, float w, float h) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        // Outer glow — 4px bigger on each side, primary colour at 30 % alpha
        sr.setColor(PR, PG, PB, GLOW_ALPHA);
        sr.rect(x - GLOW_EXPAND, y - GLOW_EXPAND,
                w + GLOW_EXPAND * 2f, h + GLOW_EXPAND * 2f);
        // Button interior — near-black solid fill
        sr.setColor(BR, BG, BB, 0.92f);
        sr.rect(x, y, w, h);
        sr.end();

        // Border — 2px line, solid primary colour
        sr.begin(ShapeRenderer.ShapeType.Line);
        Gdx.gl20.glLineWidth(BORDER_W);
        sr.setColor(PR, PG, PB, 1f);
        sr.rect(x, y, w, h);
        sr.end();
        Gdx.gl20.glLineWidth(1f);

        // Label centred inside button, primary colour
        layout.setText(font, label);
        float tx = x + (w - layout.width)  * 0.5f;
        float ty = y + (h + layout.height) * 0.5f;

        batch.begin();
        font.setColor(PR, PG, PB, 1f);
        font.draw(batch, label, tx, ty);
        font.setColor(Color.WHITE);
        batch.end();
    }
}
