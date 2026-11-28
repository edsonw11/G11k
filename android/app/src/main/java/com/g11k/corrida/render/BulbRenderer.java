package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.game.Layout;
import com.g11k.corrida.race.Headlights;

/** The big round light bulb button: LIGUE OS FARÓIS! with the bar of the time left before the lights turn on alone. */
final class BulbRenderer {
    private final Kit k;

    BulbRenderer(Kit k) {
        this.k = k;
    }

    void draw(Canvas c, RaceFrame f) {
        Headlights h = f.race.lights;
        if (!h.bulbShowing()) return;
        float t = f.race.clock;
        float cx = f.half, cy = f.top + Layout.BULB_Y;
        float rad = Layout.BULB_R * (1 + 0.08f * (float) Math.sin(t * 10));
        for (int i = 0; i < 8; i++) { // rays
            double an = i * Math.PI / 4 + t * 2;
            k.line(c, cx + (float) Math.cos(an) * (rad + 3), cy + (float) Math.sin(an) * (rad + 3), cx + (float) Math.cos(an) * (rad + 9),
                    cy + (float) Math.sin(an) * (rad + 9), 2f, 0xFFFFE066);
        }
        k.circle(c, cx, cy, rad + 2, Kit.OUTLINE);
        k.circle(c, cx, cy, rad, 0xFFFFE23A);
        k.circle(c, cx - rad * 0.2f, cy - rad * 0.2f, rad * 0.6f, 0xFFFFF7B0);
        k.circle(c, cx - rad * 0.45f, cy - rad * 0.5f, rad * 0.16f, 0x99FFFFFF);
        k.line(c, cx - 5, cy + 6, cx - 2, cy - 2, 1.5f, 0xFFE08A1E); // filament
        k.line(c, cx - 2, cy - 2, cx + 2, cy + 3, 1.5f, 0xFFE08A1E);
        k.line(c, cx + 2, cy + 3, cx + 5, cy - 4, 1.5f, 0xFFE08A1E);
        k.rect(c, cx - 6, cy + rad - 1, 12, 5, Kit.OUTLINE); // the screw base
        k.rect(c, cx - 5, cy + rad, 10, 3, 0xFFB0B8C0);
        k.rect(c, cx - 22, cy + rad + 7, 44, 4, Kit.OUTLINE);
        k.rect(c, cx - 21, cy + rad + 8, 42 * h.bulbLeft(), 2, 0xFFFFE23A);
        if (((int) (t * 4)) % 2 == 0) k.text(c, "LIGUE OS FARÓIS!", cx, cy + rad + 13, 1, Kit.WHITE);
    }
}
