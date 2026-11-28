package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.look.EnvLook;

/** Rain and snow falling over the screen (also snow at night and blizzards), and the heat haze; drawn from the clock only. */
final class WeatherFallRenderer {
    private final Kit k;
    private final SkyFxRenderer skyFx;

    WeatherFallRenderer(Kit k) {
        this.k = k;
        this.skyFx = new SkyFxRenderer(k);
    }

    void draw(Canvas c, RaceFrame f) {
        EnvLook e = f.look;
        float t = f.race.clock;
        int h = f.h;
        skyFx.haze(c, f);
        if (e.rain > 0.02f) {
            int n = (int) (70 * e.rain);
            int col = Colors.alpha((int) (150 * e.rain), 0xB4D8FF);
            for (int i = 0; i < n; i++) {
                float fx = (i * 0.6180339f) % 1f, sp = 1.5f + (i % 5) * 0.12f;
                float y = ((i * 0.37f + t * sp) % 1f) * h, x = fx * f.w - y * 0.08f;
                k.line(c, x, y, x - 1.5f, y + 5, 1f, col);
            }
        }
        boolean nightSnow = f.track.spec.scenery.nightSnow;
        float snow = Math.max(e.snow, nightSnow ? Math.max(0f, Math.min(1f, (e.dark - 0.3f) / 0.4f)) : 0f);
        if (snow > 0.02f) {
            int n = (int) (64 * snow);
            for (int i = 0; i < n; i++) {
                float fx = (i * 0.7548777f) % 1f, sp = 0.12f + (i % 4) * 0.035f;
                float y = ((i * 0.31f + t * sp) % 1f) * h;
                float x = fx * f.w + (float) Math.sin(t * 1.4f + i) * 6;
                float sz = i % 3 == 0 ? 2 : 1;
                k.rect(c, x, y, sz, sz, 0xFFFFFFFF);
            }
        }
        if (e.snow > 0.3f && f.track.spec.stormAt(f.race.progress())) blizzard(c, f, e.snow);
    }

    /** A blizzard: a white veil, and many flakes blown sideways and fast. */
    private void blizzard(Canvas c, RaceFrame f, float amount) {
        float t = f.race.clock;
        k.rect(c, 0, 0, f.w, f.h, Colors.alpha((int) (amount * 60), 0xFFFFFF));
        int n = (int) (110 * amount);
        for (int i = 0; i < n; i++) {
            float sp = 0.5f + (i % 5) * 0.08f;
            float y = ((i * 0.41f + t * sp) % 1f) * f.h;
            float x = (((i * 0.6180339f) % 1f) + t * (0.7f + (i % 3) * 0.15f)) % 1f * f.w;
            k.line(c, f.w - x, y, f.w - x - 5, y + 2, 1f, Colors.alpha(200, 0xFFFFFF));
        }
    }
}
