package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.race.Particle;

/** Sparkles, knocked cones, water drops and the +1 of a near miss. */
final class ParticleRenderer {
    private final Kit k;
    private final Sprites s;

    ParticleRenderer(Kit k, Sprites s) {
        this.k = k;
        this.s = s;
    }

    void draw(Canvas c, RaceFrame f) {
        for (Particle p : f.race.fx.list) {
            float x = f.half + p.x, y = f.h + p.y;
            switch (p.kind) {
                case SPARK:
                    k.sprite(c, s.star, x - 3, y - 3);
                    break;
                case DROP:
                    k.rect(c, x, y, 3, 3, 0xFFB8D8F0);
                    break;
                case PLUS_ONE:
                    k.text(c, "+1", x, y, 1, 0xFFFFD23A);
                    break;
                default:
                    c.save();
                    c.rotate(p.life * 900, x, y);
                    k.sprite(c, s.cone, x - s.cone.getWidth() / 2f, y - s.cone.getHeight() / 2f);
                    c.restore();
                    break;
            }
        }
    }
}
