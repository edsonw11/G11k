package com.g11k.corrida.render;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import com.g11k.corrida.R;
import com.g11k.corrida.look.Projection;
import com.g11k.corrida.race.Road;
import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.gate.GateRunner;
import java.util.HashMap;
import java.util.Map;

/**
 * Question gates ahead. A big sign over the road (the question as text, or a picture for kids) and the answers painted
 * flat on their lanes, both growing as the gate comes closer: the text takes the biggest pixel scale that fits, so it can
 * be read at speed on a 180 px screen. After an answer the screen flashes green (right) or a soft red (wrong). Pictures
 * are the drawables edu_<name> (tools/edu_art.py); without them the sign falls back to text.
 */
final class GateRenderer {
    private static final int SIGN = 0xFF1F5FB8, POST = 0xFF8A8F99, WHITE_EDGE = 0xFFFFFFFF;
    private static final int[] PLATES = {0xD02E7BD5, 0xD0C0560A, 0xD08E44AD};
    private static final int DOT = 0xFFFFD23A, GREEN = 0x2EC050, RED = 0xD04848;
    private static final int PLATE_SLOTS = 6;
    private static final float LANE_HALF = 0.27f;

    private final Kit k;
    private final Resources res;
    private final Map<String, Bitmap> icons = new HashMap<>();

    GateRenderer(Kit k) {
        this(k, null);
    }

    GateRenderer(Kit k, Resources res) {
        this.k = k;
        this.res = res;
    }

    void draw(Canvas c, RaceFrame f) {
        GateRunner g = f.race.gates;
        Projection p = f.proj;
        for (int n = 0; n < g.count(); n++) {
            if (g.resolved(n)) continue;
            int i = g.segment(n) - p.base;
            if (i < 2 || i >= p.count || p.scale[i] <= 0 || !p.visible[i] || p.sy[i] - 2 > p.clip[i]) continue;
            float dw = Math.min(f.w - 4f, Road.ROAD_W * 2.2f * p.scale[i] * f.half);
            if (dw < 14) continue;
            Gate gate = g.gate(n);
            lanes(c, p, gate, i);
            sign(c, p, gate, i, dw);
        }
        flash(c, f, g);
    }

    // ---- answers on the road

    private void lanes(Canvas c, Projection p, Gate gate, int i) {
        int near = Math.max(1, i - PLATE_SLOTS), far = i - 1;
        if (far <= near || p.scale[near] <= 0 || p.scale[far] <= 0 || !p.visible[near] || !p.visible[far]) return;
        float ny = p.sy[near], fy = p.fy[far];
        float ph = ny - fy;
        if (ph < 2) return;
        for (int lane = 0; lane < 3; lane++) {
            String a = gate.answer(lane);
            if (a == null) continue;
            float nx = p.sx[near] + Road.LANES[lane] * p.sw[near], fx = p.fx[far] + Road.LANES[lane] * p.fw[far];
            float nh = p.sw[near] * LANE_HALF, fh = p.fw[far] * LANE_HALF;
            k.quad(c, nx - nh - 1, ny, nx + nh + 1, ny, fx + fh + 1, fy, fx - fh - 1, fy, Kit.OUTLINE);
            k.quad(c, nx - nh, ny, nx + nh, ny, fx + fh, fy, fx - fh, fy, PLATES[lane]);
            float meanW = nh + fh;
            int s = fit(a, meanW * 0.96f, ph - 2, true);
            if (s == 0) continue;
            k.text(c, a, (nx + fx) / 2, (ny + fy) / 2 - 3.5f * s, s, Kit.WHITE);
        }
    }

    // ---- the sign

    private void sign(Canvas c, Projection p, Gate gate, int i, float dw) {
        float bh = Math.max(9, Math.min(60, dw * 0.30f)), cx = p.sx[i], bottom = p.sy[i] - dw * 0.42f, top = bottom - bh;
        float post = Math.max(1, dw * 0.03f);
        k.rect(c, cx - dw * 0.38f, bottom, post, p.sy[i] - bottom, POST);
        k.rect(c, cx + dw * 0.38f - post, bottom, post, p.sy[i] - bottom, POST);
        k.rect(c, cx - dw / 2 - 1, top - 1, dw + 2, bh + 2, Kit.OUTLINE);
        k.rect(c, cx - dw / 2, top, dw, bh, WHITE_EDGE);
        k.rect(c, cx - dw / 2 + 1, top + 1, dw - 2, bh - 2, SIGN);
        Bitmap pic = gate.icon == null ? null : icon(gate.icon);
        if (pic != null) pictures(c, pic, gate.iconCount, cx, top, dw, bh);
        else if (gate.icon != null && gate.iconCount > 1) dots(c, gate.iconCount, cx, top, dw, bh);
        else text(c, gate.prompt, cx, top, dw, bh);
    }

    private void text(Canvas c, String s, float cx, float top, float dw, float bh) {
        int sc = fit(s, dw - 6, bh - 2, false);
        if (sc > 0) k.text(c, s, cx, top + bh / 2 - 3.5f * sc, sc, Kit.WHITE);
    }

    /** n copies of a picture in one or two rows, as big as the board allows. */
    private void pictures(Canvas c, Bitmap pic, int n, float cx, float top, float dw, float bh) {
        int rows = n > 5 ? 2 : 1, cols = (n + rows - 1) / rows;
        float size = Math.min((bh - 3) / rows, (dw - 4) / cols);
        size = Math.min(size, 40);
        if (size < 4) return;
        for (int r = 0; r < rows; r++) {
            int inRow = r == 0 ? cols : n - cols;
            float y = top + (bh - size * rows) / 2 + r * size;
            for (int j = 0; j < inRow; j++) {
                float x = cx - size * inRow / 2 + j * size;
                k.sprite(c, pic, x, y, x + size, y + size, k.bmp);
            }
        }
    }

    /** Fallback for a counting gate without art: dots. */
    private void dots(Canvas c, int n, float cx, float top, float dw, float bh) {
        int rows = n > 5 ? 2 : 1, cols = (n + rows - 1) / rows;
        float size = Math.min(Math.min((bh - 3) / rows, (dw - 4) / cols), 24);
        if (size < 3) return;
        for (int r = 0; r < rows; r++) {
            int inRow = r == 0 ? cols : n - cols;
            float y = top + (bh - size * rows) / 2 + r * size + size / 2;
            for (int j = 0; j < inRow; j++) k.circle(c, cx - size * inRow / 2 + j * size + size / 2, y, size * 0.4f, DOT);
        }
    }

    /**
     * The biggest scale (3, 2, 1) whose text fits in the box, or 0. A short lane word may keep scale 1 even when a little
     * wide (lane plates overlap a bit) as long as it is not tiny.
     */
    private int fit(String s, float maxW, float maxH, boolean keepSmall) {
        for (int sc = 3; sc >= 1; sc--) {
            if (PixelFont.width(s, sc) <= maxW && 7 * sc + 2 <= maxH) return sc;
        }
        return keepSmall && maxH >= 9 && maxW >= 22 ? 1 : 0;
    }

    // ---- feedback

    private void flash(Canvas c, RaceFrame f, GateRunner g) {
        float a = g.flash();
        if (a <= 0) return;
        int alpha = Math.round(a * (g.flashRight() ? 90 : 60));
        k.rect(c, 0, 0, f.w, f.h, (alpha << 24) | (g.flashRight() ? GREEN : RED));
    }

    // ---- pictures

    private Bitmap icon(String name) {
        if (res == null) return null;
        if (icons.containsKey(name)) return icons.get(name);
        Bitmap b = null;
        int id = res.getIdentifier("edu_" + name, "drawable", res.getResourcePackageName(R.drawable.font));
        if (id != 0) {
            b = HdCanvas.load(res, id); // with its 32 bit twin
        }
        icons.put(name, b);
        return b;
    }
}
