package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.car.Driver;

/** The heads of the crew seen from behind through the rear window, behind a light glass tint. */
final class CrewRenderer {
    static final int SKIN = 0xFFE8B48C, BOW = 0xFFDE202C, GLASS = 0x3390D8F0;
    private final Kit k;

    CrewRenderer(Kit k) {
        this.k = k;
    }

    /** left, top: the car sprite's corner on screen; scale: screen pixels per sprite pixel. */
    void draw(Canvas c, Crew crew, CarSpec car, float left, float top, float scale, float clock, float speed) {
        float wl = left + car.windowLeft * scale, wr = left + car.windowRight * scale;
        float wt = top + car.windowTop * scale, wb = top + car.windowBottom * scale;
        c.save();
        c.clipRect(wl, wt, wr, wb);
        float jig = speed > 100 && ((int) (clock * 6)) % 2 == 0 ? scale * 0.4f : 0;
        float bottom = top + (car.windowBottom + 1) * scale;
        for (int i = 0; i < crew.riders.size(); i++) {
            Driver d = crew.riders.get(i);
            float bob = i % 2 == 0 ? -jig : jig; // the two heads bob in turn on the bumps
            head(c, left + car.seatX(i) * scale, bottom + bob, d.headRadius * scale, d.hair, d.bow);
        }
        k.p.setColor(GLASS);
        c.drawRect(wl, wt, wr, wb, k.p);
        c.restore();
    }

    private void head(Canvas c, float cx, float bottom, float r, int hair, boolean bow) {
        float cy = bottom - r;
        k.circle(c, cx, cy, r + 1, Kit.OUTLINE);
        k.p.setColor(SKIN); // ears and neck
        c.drawRect(cx - r - 1, cy, cx + r + 1, cy + r * 0.45f, k.p);
        c.drawRect(cx - r * 0.45f, cy, cx + r * 0.45f, bottom + 1, k.p);
        k.circle(c, cx, cy, r, hair);
        if (bow) {
            k.p.setColor(BOW);
            c.drawRect(cx + r * 0.2f, cy - r - 1, cx + r + 1, cy - r * 0.3f, k.p);
        }
    }
}
