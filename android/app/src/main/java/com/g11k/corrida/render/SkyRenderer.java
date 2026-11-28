package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.look.EnvLook;

/** The sky gradient, stars and moon at night, the sun and the far ground (clouds, ridges and towers are in HillsRenderer, which hides what is behind them). */
final class SkyRenderer {
    static final int CLOUD = 0xFFE9FCF4;
    private final Kit k;
    private final Shading sh;
    private final SkyFxRenderer fx;

    SkyRenderer(Kit k, Shading sh) {
        this.k = k;
        this.sh = sh;
        this.fx = new SkyFxRenderer(k);
    }

    void draw(Canvas c, RaceFrame f) {
        EnvLook e = f.look;
        int w = f.w;
        float hz = f.horizon, k90 = hz / 90f; // G12k drew the sky for a horizon at 90
        int bands = 14;
        float bh = (hz - 6) / bands;
        for (int i = 0; i < bands; i++) k.rect(c, 0, i * bh, w, bh + 1, Colors.mix(e.skyTop, e.skyBot, i / (bands - 1f)));
        float stars = Math.max(0f, Math.min(1f, (e.dark - 0.12f) / 0.5f));
        if (stars > 0.02f) {
            int sd = 0x3C7;
            for (int i = 0; i < 30; i++) {
                sd = sd * 1103515245 + 12345;
                float sx = ((sd >>> 8) & 0xFFFF) / 65535f * w;
                sd = sd * 1103515245 + 12345;
                float sy = ((sd >>> 8) & 0xFFFF) / 65535f * (hz - 28);
                float tw = 0.6f + 0.4f * (float) Math.sin(f.race.clock * 3 + i);
                k.rect(c, (int) sx, (int) sy, i % 5 == 0 ? 2 : 1, i % 5 == 0 ? 2 : 1, Colors.alpha((int) (stars * tw * 255), 0xFFFFFF));
            }
            k.circle(c, w * 0.78f, 26 * k90, 7, Colors.alpha((int) (stars * 255), 0xFFF3C4));
            k.circle(c, w * 0.78f + 3, 26 * k90 - 2, 6, Colors.alpha((int) (stars * 255), Colors.mix(e.skyTop, e.skyBot, 0.2f)));
        }
        fx.aurora(c, f);
        if (e.sunA > 0.02f) {
            float sx = w * 0.3f, sy = e.sunY * k90, big = e.sunset ? 12 : 8;
            k.circle(c, sx, sy, big + 6, Colors.alpha((int) (e.sunA * 90), 0xFFD27A));
            k.circle(c, sx, sy, big, Colors.alpha((int) (e.sunA * 255), Colors.mix(0xFFFFE27A, 0xFFFFA45C, (e.sunY - 20) / 56f)));
        }
        sh.reset();
        int ground = f.pal.grassA;
        if (e.snow > 0) ground = Colors.mix(ground, 0xFFF4F8FB, e.snow * 0.95f);
        if (e.rain > 0) ground = Colors.mix(ground, 0xFF3F7A2A, e.rain * 0.3f);
        k.rect(c, 0, hz, w, f.h - hz, sh.col(ground));
    }
}
