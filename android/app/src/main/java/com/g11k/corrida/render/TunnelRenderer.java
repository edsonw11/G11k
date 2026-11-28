package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.race.Road;

/** Inside a tunnel: the mountain face at the mouth, dark rock, walls with an amber stripe, a ceiling lamp every 6 segments. */
final class TunnelRenderer {
    static final int ROCK = 0xFF14161C;
    static final float HEIGHT = 1700f;
    /** The G12k tunnel height was drawn with a 90 / 160 pixel ratio: kept so the tunnel has the same shape. */
    static final float ASPECT = 90f / 160f;
    private final Kit k;
    private final Shading sh;

    TunnelRenderer(Kit k, Shading sh) {
        this.k = k;
        this.sh = sh;
    }

    void segment(Canvas c, RaceFrame f, int idx, float x1, float y1, float w1, float x2, float y2, float w2) {
        float k1 = w1 / Road.ROAD_W * ASPECT, k2 = w2 / Road.ROAD_W * ASPECT;
        float ct1 = y1 - HEIGHT * k1, ct2 = y2 - HEIGHT * k2;
        float xl1 = x1 - w1 * 1.45f, xr1 = x1 + w1 * 1.45f, xl2 = x2 - w2 * 1.45f, xr2 = x2 + w2 * 1.45f;
        boolean first = idx == 0 || !f.track.get(idx - 1).tunnel;
        if (first) { // the face of the mountain with a concrete frame around the mouth
            float top = ct1 - (y1 - ct1) * 0.45f;
            k.rect(c, x1 - w1 * 3.6f, top, w1 * 7.2f, y1 - top, 0xFF7A6E60);
            k.rect(c, x1 - w1 * 3.6f, top, w1 * 7.2f, Math.max(1, (y1 - top) * 0.12f), 0xFF5E5448);
            k.rect(c, xl1 - w1 * 0.14f, ct1 - (y1 - ct1) * 0.1f, xr1 - xl1 + w1 * 0.28f, y1 - ct1 + (y1 - ct1) * 0.1f, 0xFFB5B0A6);
        }
        k.rect(c, 0, y2, f.w, y1 - y2 + 1, ROCK);
        int pool = idx % 6 == 0 ? 3 : idx % 6 == 1 ? 2 : idx % 6 == 2 ? 1 : 0; // light of the lamp on the road and walls
        float glow = pool * 0.11f;
        int wall = Colors.mix((idx / 2) % 2 == 0 ? 0xFF3C3F49 : 0xFF33363F, 0xFFFFE9A8, glow * 0.8f);
        k.quad(c, xl1, y1, xr1, y1, xr2, y2, xl2, y2, Colors.mix(0xFF23252C, 0xFFFFE9A8, glow * 0.5f));
        k.quad(c, xl1, ct1, xl1, y1, xl2, y2, xl2, ct2, wall);
        k.quad(c, xr1, ct1, xr1, y1, xr2, y2, xr2, ct2, wall);
        float a1 = y1 - (y1 - ct1) * 0.27f, b1 = y1 - (y1 - ct1) * 0.36f, a2 = y2 - (y2 - ct2) * 0.27f, b2 = y2 - (y2 - ct2) * 0.36f;
        int amber = Colors.mix(0xFF9A6A24, 0xFFFFC24A, glow);
        k.quad(c, xl1, b1, xl1, a1, xl2, a2, xl2, b2, amber);
        k.quad(c, xr1, b1, xr1, a1, xr2, a2, xr2, b2, amber);
        k.quad(c, xl1, ct1, xr1, ct1, xr2, ct2, xl2, ct2, 0xFF1D1F26);
        if (idx % 6 == 0) { // the lamp, passing by in rhythm
            float lw1 = w1 * 0.5f, lw2 = w2 * 0.5f, t2 = ct2 + (y2 - ct2) * 0.03f;
            k.quad(c, x1 - lw1 * 1.5f, ct1, x1 + lw1 * 1.5f, ct1, x2 + lw2 * 1.5f, t2, x2 - lw2 * 1.5f, t2, 0x55FFE9A8);
            k.quad(c, x1 - lw1, ct1, x1 + lw1, ct1, x2 + lw2, t2, x2 - lw2, t2, 0xFFFFF4C0);
        }
        float bank = w1 / 10, bank2 = w2 / 10;
        int ec = sh.colLine(idx % 2 == 0 ? f.pal.rumbleA : f.pal.rumbleB);
        k.quad(c, x1 - w1 - bank, y1, x1 - w1, y1, x2 - w2, y2, x2 - w2 - bank2, y2, ec);
        k.quad(c, x1 + w1 + bank, y1, x1 + w1, y1, x2 + w2, y2, x2 + w2 + bank2, y2, ec);
        k.quad(c, x1 - w1, y1, x1 + w1, y1, x2 + w2, y2, x2 - w2, y2, Colors.mix(sh.col(f.pal.roadA), 0xFFFFE9A8, glow));
        if ((idx / 3) % 2 == 0) {
            float l1 = w1 / 28, l2 = w2 / 28;
            for (int d = -1; d <= 1; d += 2) {
                float c1 = x1 + d * w1 / 3, c2 = x2 + d * w2 / 3;
                k.quad(c, c1 - l1, y1, c1 + l1, y1, c2 + l2, y2, c2 - l2, y2, sh.colLine(f.pal.lane));
            }
        }
    }
}
