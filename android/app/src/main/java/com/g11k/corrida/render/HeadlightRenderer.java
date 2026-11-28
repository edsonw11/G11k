package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.look.Projection;
import com.g11k.corrida.race.Headlights;
import com.g11k.corrida.race.Race;
import com.g11k.corrida.race.Road;

/** The cone of light of the headlights on the road, following the curves; brighter and longer when bright. */
final class HeadlightRenderer {
    private static final float[] WIDTHS = {1f, 0.66f, 0.36f};
    private static final int[] ALPHAS = {22, 26, 34};
    private final Kit k;

    HeadlightRenderer(Kit k) {
        this.k = k;
    }

    void draw(Canvas c, RaceFrame f) {
        Race r = f.race;
        int level = r.lights.level();
        if (level == Headlights.OFF) return;
        boolean bright = level == Headlights.BRIGHT;
        Projection p = f.proj;
        int slot = Math.min(p.count - 1, (int) (bright ? Shading.CONE_BRIGHT : Shading.CONE_DIM));
        float cx = f.half + (Road.LANES[r.car.lane] - r.car.x) * 50, topX = f.half, topY = f.horizon + 6, topW = 18;
        if (slot >= 0 && p.scale[slot] > 0 && p.visible[slot]) {
            topX = p.xAt(slot, r.car.x, f.w);
            topY = p.sy[slot];
            topW = Math.max(10f, p.sw[slot] * 0.55f);
        }
        float flick = bright ? 1f : 0.9f + 0.1f * (float) Math.sin(r.clock * 9);
        float dark = Math.max(0.25f, Math.min(1f, Math.max(f.look.dark, f.inTunnel ? 0.8f : 0f) + 0.3f));
        float boost = bright ? 1.9f : 1f;
        float botW = (bright ? 82 : 56) * f.w / 320f + 14;
        for (int i = 0; i < 3; i++) {
            int a = (int) (ALPHAS[i] * boost * flick * (0.5f + 0.5f * dark));
            k.quad(c, cx - botW * WIDTHS[i], f.h, cx + botW * WIDTHS[i], f.h, topX + topW * WIDTHS[i], topY,
                    topX - topW * WIDTHS[i], topY, Colors.alpha(a, 0xFFF0B0));
        }
        if (bright) { // a sparkle of light at the end of the cone
            float tw = (float) Math.sin(r.clock * 12);
            k.circle(c, topX, topY + 2, 3 + tw, Colors.alpha((int) (80 + 40 * tw), 0xFFFFFF));
        }
    }
}
