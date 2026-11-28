package com.g11k.corrida.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LightingColorFilter;
import android.graphics.Paint;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.look.Projection;
import com.g11k.corrida.race.GhostSource;
import com.g11k.corrida.race.Item;
import com.g11k.corrida.race.ItemKind;
import com.g11k.corrida.race.RaceState;
import com.g11k.corrida.race.Road;
import com.g11k.corrida.race.Segment;
import com.g11k.corrida.race.TrafficCar;
import com.g11k.corrida.track.Prop;

/** The sprites on the road, far to near: coins, cones, ramps, boost pads, props, landmarks, the finish arch and the traffic. */
final class ItemRenderer {
    static final float CAR_W = 420f, FINISH_W = Road.ROAD_W * 2.9f;
    private final Kit k;
    private final Shading sh;
    private final Sprites s;
    private final PropArt art;
    /** Red blink of the car that hit the player, and the translucent ghost. */
    private final Paint flashPaint = new Paint(), ghostPaint = new Paint();

    ItemRenderer(Kit k, Shading sh, Sprites s, PropArt art) {
        this.k = k;
        this.sh = sh;
        this.s = s;
        this.art = art;
        flashPaint.setColorFilter(new LightingColorFilter(0xFFFF5050, 0x00601010));
        ghostPaint.setAlpha(110);
    }

    void draw(Canvas c, RaceFrame f) {
        Projection p = f.proj;
        int lights = f.race.lights.level();
        int ghostSlot = ghostSlot(f);
        for (int i = p.count - 1; i > 0; i--) {
            if (p.scale[i] <= 0) continue;
            Segment seg = f.track.get(p.base + i);
            for (Item it : seg.items) {
                if (it.gone) continue;
                if (seg.tunnel && (it.kind == ItemKind.PROP || it.kind == ItemKind.LANDMARK)) continue; // nothing grows inside the mountain
                float side = it.kind.inLane() ? 1f : Road.SIDE_SCALE;
                float sx = p.xAt(i, it.offset * side, f.w);
                item(c, f, it, i, sx, sh.paintFor(role(it), seg.tunnel, i, lights));
            }
            for (TrafficCar t : f.race.traffic.cars) {
                if (f.track.segIndex(t.z) != seg.index) continue;
                float sx = p.xAt(i, t.offset, f.w);
                Bitmap b = s.cars[t.color];
                boolean blink = t.flash > 0 && ((int) (f.race.clock * 10)) % 2 == 0;
                sprite(c, f, b, CAR_W, i, sx, 0, blink ? flashPaint : sh.paintFor(Shading.READABLE, seg.tunnel, i, lights));
                tailLights(c, f, i, sx, b, seg.tunnel ? 0.85f : f.look.dark);
                tag(c, f, t, b, i, sx);
            }
            if (i == ghostSlot) {
                float gx = p.xAt(i, f.race.ghost().xAt(f.race.stats.time), f.w);
                sprite(c, f, s.cars[0], CAR_W, i, gx, 0, ghostPaint);
            }
        }
    }

    /** The slot where the ghost car is now, or -1 (no ghost, not racing, or out of sight). */
    private static int ghostSlot(RaceFrame f) {
        GhostSource g = f.race.ghost();
        if (g == null || f.race.state() != RaceState.RACING) return -1;
        float z = g.zAt(f.race.stats.time);
        if (Float.isNaN(z)) z = f.race.car.playerZ() + GhostSource.GHOST_AHEAD_SEGS * Road.SEG;
        int slot = f.track.segIndex(z) - f.proj.base;
        return slot > 0 && slot < f.proj.count ? slot : -1;
    }

    /** The rival's name above its car, and a red ! over the car that just hit the player. */
    private void tag(Canvas c, RaceFrame f, TrafficCar t, Bitmap b, int i, float sx) {
        Projection p = f.proj;
        boolean hit = t.flash > 0;
        if ((!t.rival() && !hit) || p.sy[i] > p.clip[i] + 2) return;
        float dw = CAR_W * p.scale[i] * f.half;
        if (dw < 12) return;
        float top = p.sy[i] - dw * b.getHeight() / b.getWidth() - 9;
        if (hit) k.text(c, "!", sx, top - (t.rival() ? 8 : 0), 2, 0xFFFF5A4A);
        if (t.rival()) k.text(c, t.name, sx, top, 1, 0xFFFFD23A);
    }

    private static int role(Item it) {
        if (it.kind.glows() || (it.prop != null && it.prop.glows()) || it.kind == ItemKind.FINISH) return Shading.GLOW;
        if (it.kind.inLane()) return Shading.READABLE;
        return Shading.SCENERY;
    }

    private void item(Canvas c, RaceFrame f, Item it, int i, float sx, Paint paint) {
        switch (it.kind) {
            case COIN: sprite(c, f, s.coin, 140, i, sx, 0.6f, paint); break;
            case CONE: sprite(c, f, s.cone, 190, i, sx, 0, paint); break;
            case RAMP: sprite(c, f, s.ramp, 520, i, sx, 0, paint); break;
            case BOOST: boostPad(c, f, i, sx); break;
            case BOX: box(c, f, i, sx); break;
            case PROP:
                sprite(c, f, art.bitmap(it.prop, it.variant), PropArt.worldWidth(it.prop), i, sx, 0, paint);
                if (it.prop == Prop.LAMP) lampGlow(c, f, i, sx);
                break;
            case LANDMARK: sprite(c, f, art.landmark(it.landmark.kind), it.landmark.kind.worldWidth, i, sx, 0, paint); break;
            case FINISH: sprite(c, f, s.finishArch, FINISH_W, i, sx, 0, paint); break;
            default: break;
        }
    }

    /** A sprite standing on the road at slot i, cut where a hill in front hides it. lift: fraction of its height above the road. */
    void sprite(Canvas c, RaceFrame f, Bitmap b, float worldW, int i, float sx, float lift, Paint paint) {
        Projection p = f.proj;
        float dw = worldW * p.scale[i] * f.half;
        if (dw < 1 || dw > f.w * 3) return;
        float dh = dw * b.getHeight() / b.getWidth();
        float top = p.sy[i] - dh - dh * lift;
        if (top >= p.clip[i]) return;
        if (sx + dw / 2 < 0 || sx - dw / 2 > f.w) return;
        c.save();
        c.clipRect(0, 0, f.w, p.clip[i]);
        k.sprite(c, b, sx - dw / 2, top, sx + dw / 2, top + dh, paint);
        c.restore();
    }

    private void lampGlow(Canvas c, RaceFrame f, int i, float sx) {
        Projection p = f.proj;
        float dw = 230 * p.scale[i] * f.half;
        if (f.look.dark <= 0.3f || dw <= 2 || p.sy[i] >= p.clip[i]) return;
        float gy = p.sy[i] - dw * s.lamp.getHeight() / s.lamp.getWidth() * 0.95f;
        k.circle(c, sx, gy, dw * 0.7f, Colors.alpha((int) (f.look.dark * 70), 0xFFE27A));
        k.circle(c, sx, gy, dw * 0.22f, Colors.alpha((int) (f.look.dark * 200), 0xFFF0A0));
    }

    private void boostPad(Canvas c, RaceFrame f, int i, float sx) {
        Projection p = f.proj;
        float dw = 520 * p.scale[i] * f.half;
        if (dw < 2 || p.sy[i] > p.clip[i] + 2) return;
        float dh = Math.max(2, dw * 0.22f);
        k.rect(c, sx - dw / 2, p.sy[i] - dh, dw, dh, 0xFF1FA9C9);
        int on = ((int) (f.race.clock * 10)) % 3;
        for (int b = 0; b < 3; b++) {
            float ax = sx - dw / 2 + dw * (0.2f + b * 0.25f);
            k.rect(c, ax, p.sy[i] - dh, Math.max(1, dw * 0.1f), dh, b == on ? 0xFFFFFFFF : 0xFF29E0FF);
        }
    }

    /** An item box: a golden crate with a question mark, bobbing a little. */
    private void box(Canvas c, RaceFrame f, int i, float sx) {
        Projection p = f.proj;
        float dw = 240 * p.scale[i] * f.half;
        if (dw < 2 || p.sy[i] > p.clip[i] + 2) return;
        float bob = (float) Math.sin(f.race.clock * 5 + i) * dw * 0.08f;
        float top = p.sy[i] - dw * 1.3f + bob;
        k.rect(c, sx - dw / 2 - 1, top - 1, dw + 2, dw + 2, Kit.OUTLINE);
        k.rect(c, sx - dw / 2, top, dw, dw, 0xFFFFC83A);
        k.rect(c, sx - dw / 2, top + dw * 0.75f, dw, dw * 0.25f, 0xFFE09A1E);
        if (dw >= 9) k.text(c, "?", sx + 0.5f, top + dw / 2 - 3.5f, 1, Kit.WHITE);
    }

    /** Two red lights on the back of a car when it is dark. */
    private void tailLights(Canvas c, RaceFrame f, int i, float sx, Bitmap car, float dark) {
        Projection p = f.proj;
        if (dark < 0.25f || p.sy[i] > p.clip[i] + 2) return;
        float dw = CAR_W * p.scale[i] * f.half;
        if (dw < 1.5f) return;
        float dh = dw * car.getHeight() / car.getWidth();
        float ly = p.sy[i] - dh * 0.32f, rad = Math.max(1f, dw * 0.07f);
        for (int d = -1; d <= 1; d += 2) {
            float lx = sx + d * dw * 0.34f;
            k.circle(c, lx, ly, rad * 2.6f, Colors.alpha((int) (dark * 90), 0xFF3030));
            k.circle(c, lx, ly, rad, 0xFFFF3A3A);
        }
    }
}
