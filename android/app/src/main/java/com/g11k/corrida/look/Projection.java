package com.g11k.corrida.look;

import com.g11k.corrida.race.Road;
import com.g11k.corrida.race.Segment;
import com.g11k.corrida.race.Track;

/**
 * Classic pseudo 3D for a portrait screen: projects the Road.DRAW segments ahead of the camera, near to far, so hills
 * hide what is behind them (clip). The horizon sits at HORIZON of the height; the road under the car touches the bottom.
 * Hill heights are flattened by HILL_SCALE so the tall screen does not exaggerate them. Slot i is segment base + i.
 * ground[i] says the road quad of slot i must be drawn, from (sx, sy, sw) at its near edge to (fx, fy, fw) at its far
 * edge; sw is half the road width in pixels.
 */
public final class Projection {
    public static final int N = Road.DRAW;
    public static final float HORIZON = 0.33f, HILL_SCALE = 0.4f;

    public final float[] scale = new float[N], sx = new float[N], sy = new float[N], sw = new float[N], clip = new float[N];
    public final float[] fx = new float[N], fy = new float[N], fw = new float[N];
    public final boolean[] visible = new boolean[N], ground = new boolean[N];
    public int base, count;
    /** Screen y of the horizon, and pixels per world unit of height at scale 1. */
    public float horizon, vScale;

    public static float horizonY(int h) {
        return Math.round(h * HORIZON);
    }

    /** cameraZ: camera along the road; camX: camera across (world units); groundY: road height under the car. */
    public void compute(Track t, float cameraZ, float camX, float groundY, int w, int h) {
        float half = w / 2f;
        horizon = horizonY(h);
        vScale = h - horizon;
        int n = t.size();
        base = t.segIndex(cameraZ);
        Segment baseSeg = t.get(base);
        float basePercent = (cameraZ % Road.SEG) / Road.SEG;
        float x = 0, dx = -(baseSeg.curve * basePercent);
        float maxy = h;
        count = 0;
        for (int i = 0; i < N; i++) {
            visible[i] = false;
            ground[i] = false;
            scale[i] = 0;
            int idx = base + i;
            if (idx >= n) continue;
            count = i + 1;
            Segment s = t.get(idx);
            float z1 = idx * Road.SEG - cameraZ, z2 = (idx + 1) * Road.SEG - cameraZ;
            clip[i] = maxy;
            scale[i] = z1 > 1 ? Road.CAM_DEPTH / z1 : 0;
            if (z1 <= Road.CAM_DEPTH) {
                x += dx;
                dx += s.curve;
                continue;
            }
            float sc2 = Road.CAM_DEPTH / z2;
            float h1 = Road.CAM_H - (s.y1 - groundY) * HILL_SCALE, h2 = Road.CAM_H - (s.y2 - groundY) * HILL_SCALE;
            sx[i] = half + scale[i] * (x - camX) * half;
            sy[i] = horizon + scale[i] * h1 * vScale;
            sw[i] = scale[i] * Road.ROAD_W * half;
            fx[i] = half + sc2 * (x + dx - camX) * half;
            fy[i] = horizon + sc2 * h2 * vScale;
            fw[i] = sc2 * Road.ROAD_W * half;
            x += dx;
            dx += s.curve;
            if (fy[i] >= sy[i] || fy[i] >= maxy) continue;
            visible[i] = true;
            if (sy[i] > h + 40 && fy[i] > h) continue;
            ground[i] = true;
            maxy = fy[i];
        }
    }

    /** Screen x of something at offset (road widths) on slot i. */
    public float xAt(int i, float offset, int w) {
        return sx[i] + scale[i] * offset * Road.ROAD_W * (w / 2f);
    }
}
