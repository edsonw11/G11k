package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.look.EnvLook;
import com.g11k.corrida.look.Projection;
import com.g11k.corrida.race.Segment;
import com.g11k.corrida.track.Palette;

/** The ground of each projected segment, near to far: grass, road edges, road, lane lines, checkered start and finish. */
final class RoadRenderer {
    private final Kit k;
    private final Shading sh;
    private final TunnelRenderer tunnel;

    RoadRenderer(Kit k, Shading sh, TunnelRenderer tunnel) {
        this.k = k;
        this.sh = sh;
        this.tunnel = tunnel;
    }

    void draw(Canvas c, RaceFrame f) {
        Projection p = f.proj;
        for (int i = 0; i < p.count; i++) {
            if (!p.ground[i]) continue;
            int idx = p.base + i;
            Segment s = f.track.get(idx);
            sh.curFog = f.look.fogAt(i);
            sh.curK = s.tunnel ? Math.max(f.look.dark, 0.82f) : f.look.dark;
            if (s.tunnel) tunnel.segment(c, f, idx, p.sx[i], p.sy[i], p.sw[i], p.fx[i], p.fy[i], p.fw[i]);
            else segment(c, f, idx, p.sx[i], p.sy[i], p.sw[i], p.fx[i], p.fy[i], p.fw[i]);
        }
    }

    private void segment(Canvas c, RaceFrame f, int idx, float x1, float y1, float w1, float x2, float y2, float w2) {
        EnvLook e = f.look;
        Palette pal = f.pal;
        boolean light = (idx / 3) % 2 == 0;
        int grass = light ? pal.grassA : pal.grassB;
        int road = light ? pal.roadA : pal.roadB;
        int edge = light ? pal.rumbleA : pal.rumbleB;
        float bank = 1f / 6f;
        if (e.snow > 0) { // white grass, white road edges
            grass = Colors.mix(grass, light ? 0xFFF4F8FB : 0xFFE1EAF3, e.snow * 0.95f);
            road = Colors.mix(road, light ? 0xFFC4CCD6 : 0xFFB8C1CC, e.snow * 0.45f);
            edge = Colors.mix(edge, light ? 0xFFFFFFFF : 0xFFDDE9F5, e.snow);
            bank = Colors.lerp(bank, 0.24f, e.snow);
        }
        if (e.rain > 0) { // wet and dark
            road = Colors.mix(road, 0xFF3D434C, e.rain * 0.55f);
            grass = Colors.mix(grass, 0xFF3F7A2A, e.rain * 0.3f);
        }
        k.rect(c, 0, y2, f.w, y1 - y2 + 1, sh.col(grass));
        float r1 = w1 * bank, r2 = w2 * bank;
        int ec = sh.colLine(edge);
        k.quad(c, x1 - w1 - r1, y1, x1 - w1, y1, x2 - w2, y2, x2 - w2 - r2, y2, ec);
        k.quad(c, x1 + w1 + r1, y1, x1 + w1, y1, x2 + w2, y2, x2 + w2 + r2, y2, ec);
        k.quad(c, x1 - w1, y1, x1 + w1, y1, x2 + w2, y2, x2 - w2, y2, sh.col(road));
        if (checkered(f, idx)) {
            checker(c, idx, x1, y1, w1, x2, y2, w2);
        } else if (light) {
            lanes(c, pal.lane, x1, y1, w1, x2, y2, w2);
        }
        if (e.rain > 0.2f && light) { // wet shine in the middle
            float l1 = w1 * 0.55f, l2 = w2 * 0.55f;
            k.quad(c, x1 - l1, y1, x1 + l1, y1, x2 + l2, y2, x2 - l2, y2, Colors.alpha((int) (e.rain * 26), 0xFFFFFF));
        }
    }

    void lanes(Canvas c, int color, float x1, float y1, float w1, float x2, float y2, float w2) {
        float l1 = w1 / 28, l2 = w2 / 28;
        int lc = sh.colLine(color);
        for (int d = -1; d <= 1; d += 2) {
            float c1 = x1 + d * w1 / 3, c2 = x2 + d * w2 / 3;
            k.quad(c, c1 - l1, y1, c1 + l1, y1, c2 + l2, y2, c2 - l2, y2, lc);
        }
    }

    private static boolean checkered(RaceFrame f, int idx) {
        return idx == f.track.startSeg || idx == f.track.startSeg + 1 || idx == f.track.finishSeg || idx == f.track.finishSeg + 1;
    }

    /** Eight black and white squares across the road, shifted on the second row. */
    private void checker(Canvas c, int idx, float x1, float y1, float w1, float x2, float y2, float w2) {
        int cells = 8;
        for (int i = 0; i < cells; i++) {
            if ((i + idx) % 2 != 0) continue;
            float a = -1 + 2f * i / cells, b = -1 + 2f * (i + 1) / cells;
            k.quad(c, x1 + a * w1, y1, x1 + b * w1, y1, x2 + b * w2, y2, x2 + a * w2, y2, sh.colLine(0xFFF2F2F2));
        }
    }
}
