package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.look.EnvLook;
import com.g11k.corrida.track.Skyline;

/**
 * Depth for the empty upper part of the screen: slow clouds, a pale far ridge and a nearer ridge (or two rows of city
 * towers) above the horizon. Each layer slides at its own speed with the curves (skyOffset), far ones slowest.
 * Colors come from the country palette and the blended look, so night, rain and snow dim them like the rest.
 */
final class HillsRenderer {
    private static final int COL = 3, CLOUDS = 5;
    private final Kit k;
    private final Shading sh;

    HillsRenderer(Kit k, Shading sh) {
        this.k = k;
        this.sh = sh;
    }

    void draw(Canvas c, RaceFrame f) {
        EnvLook e = f.look;
        sh.reset();
        float hz = f.horizon;
        clouds(c, f, hz);
        int hills = f.pal.hills;
        if (e.snow > 0) hills = Colors.mix(hills, 0xFFF4F8FB, e.snow * 0.85f);
        int far = sh.col(Colors.mix(e.skyBot, hills, 0.45f));
        float so = f.race.skyOffset;
        ridge(c, f, hz, 0.46f, so * 160, 0.031f, far);
        if (f.track.spec.scenery.skyline == Skyline.CITY) {
            towers(c, f, hz, so * 330, Colors.mix(f.pal.skyline, e.skyBot, 0.5f), 0.55f, 34);
            towers(c, f, hz, so * 520, f.pal.skyline, 1f, 27);
        } else {
            ridge(c, f, hz, 0.30f, so * 330, 0.047f, sh.col(Colors.mix(hills, e.skyBot, 0.18f)));
            ridge(c, f, hz, 0.22f, so * 520, 0.071f, sh.col(hills));
        }
    }

    /** A few flat puffs drifting very slowly in the upper sky. */
    private void clouds(Canvas c, RaceFrame f, float hz) {
        float drift = f.race.clock * 1.5f + f.race.skyOffset * 90;
        int col = sh.col(SkyRenderer.CLOUD);
        for (int i = 0; i < CLOUDS; i++) {
            float span = f.w + 60;
            float x = ((i * 53 + 17 - drift * (0.6f + 0.2f * (i % 3))) % span + span) % span - 30;
            float y = hz * (0.14f + 0.12f * ((i * 5) % 4));
            float rw = 13 + (i % 3) * 5;
            k.oval(c, x, y, rw, 4, col);
            k.oval(c, x + rw * 0.5f, y - 2, rw * 0.55f, 4.5f, col);
        }
    }

    /** One ridge of hills: columns whose top follows two sines. peak: highest top as a fraction of the horizon height. */
    private void ridge(Canvas c, RaceFrame f, float hz, float peak, float off, float freq, int color) {
        float amp = hz * peak, base = amp * 0.62f;
        for (int x = 0; x < f.w; x += COL) {
            float u = (x + off) * freq;
            float hgt = base * 0.55f + base * 0.45f * (float) Math.sin(u) + (amp - base) * (0.5f + 0.5f * (float) Math.sin(u * 2.7f + 1.3f));
            hgt = Math.max(hgt, 4f) + amp * 0.35f;
            k.rect(c, x, hz - hgt, COL, hgt + 1, color);
        }
    }

    /** A row of city towers of random widths and heights (from minH up to minH + 24), with lit windows at night. */
    private void towers(Canvas c, RaceFrame f, float hz, float off, int baseColor, float lit, float minH) {
        int color = sh.col(baseColor);
        int cell = 18;
        int first = (int) Math.floor(off / cell) - 1, last = (int) (off / cell + f.w / (float) cell) + 2;
        for (int i = first; i <= last; i++) {
            float bx = i * cell - off;
            int hgt = (int) minH + Math.floorMod(i * 37 + 11, 24);
            int bw = 12 + Math.floorMod(i * 13, 6);
            k.rect(c, bx, hz + 1 - hgt, bw, hgt, color);
            if (Math.floorMod(i, 4) == 0) k.rect(c, bx + bw / 2f - 1, hz - hgt - 5, 2, 5, color); // antenna
            if (f.look.dark > 0.4f && lit > 0.9f) {
                for (int wy = 0; wy < hgt - 4; wy += 5) {
                    if (Math.floorMod(i * 7 + wy, 3) != 0) k.rect(c, bx + 3, hz + 2 - hgt + wy, 2, 2, 0xFFFFE27A);
                    if (Math.floorMod(i * 5 + wy, 4) != 0) k.rect(c, bx + bw - 5, hz + 2 - hgt + wy, 2, 2, 0xFFFFE27A);
                }
            }
        }
    }
}
