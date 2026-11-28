package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.race.Race;

/** White streaks flying out toward the sides, more with every speed step, and the burst of lines while boosting. */
final class SpeedLinesRenderer {
    private final Kit k;

    SpeedLinesRenderer(Kit k) {
        this.k = k;
    }

    void draw(Canvas c, RaceFrame f) {
        Race r = f.race;
        int level = r.steps.level(), w = f.w;
        float t = r.clock, oy = f.horizon + 6, span = Math.max(w, f.h * 0.55f);
        float kick = r.stepKick(); // 1 right after a new speed step: a burst of lines
        if (level > 0) {
            int n = 4 + level * 5 + (int) (kick * 14);
            int col = Colors.alpha(Math.min(255, 50 + level * 26 + (int) (kick * 90)), 0xFFFFFF);
            for (int i = 0; i < n; i++) {
                float ang = (i * 2.399963f) % 6.2831f;
                float cs = (float) Math.cos(ang), sn = (float) Math.sin(ang);
                if (Math.abs(cs) < 0.35f) continue; // only toward the sides
                float q = (t * (1.2f + level * 0.15f) + i * 0.173f) % 1f;
                float r0 = span * 0.30f + q * span * 0.26f, r1 = r0 + 6 + q * (18 + level * 4 + kick * 20);
                k.line(c, w / 2f + cs * r0, oy + sn * r0 * 0.45f, w / 2f + cs * r1, oy + sn * r1 * 0.45f, level >= 3 ? 1.5f : 1f, col);
            }
        }
        if (r.car.boosting()) {
            for (int i = 0; i < 10; i++) {
                double a = (i * 0.63 + t * 0.7) % (Math.PI * 2);
                float q = (float) ((t * 3 + i * 0.37) % 1.0);
                float cx = w / 2f + (float) Math.cos(a) * (40 + q * 200);
                float cy = f.horizon + (float) Math.sin(a) * (20 + q * 90);
                k.rect(c, cx, cy, 6 + q * 10, 1, 0xAAFFFFFF);
            }
        }
    }
}
