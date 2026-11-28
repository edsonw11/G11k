package com.g11k.corrida.race;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Sparkles, knocked cones, splashes and +1 signs: short lived screen effects. */
public final class Particles {
    private static final int MAX = 120;

    public final List<Particle> list = new ArrayList<>();
    private final Random rnd;

    Particles(Random rnd) {
        this.rnd = rnd;
    }

    private Particle add(Particle.Kind kind, float x, float y, float life) {
        Particle p = new Particle(kind, x, y, life);
        if (list.size() < MAX) list.add(p);
        return p;
    }

    void sparkles(int n) {
        for (int i = 0; i < n; i++) {
            Particle p = add(Particle.Kind.SPARK, 0, -30, 0.5f);
            p.vx = rnd.nextFloat() * 160 - 80;
            p.vy = -60 - rnd.nextFloat() * 120;
        }
    }

    void splash(int n) {
        for (int i = 0; i < n; i++) {
            Particle p = add(Particle.Kind.DROP, rnd.nextFloat() * 80 - 40, -14, 0.6f);
            p.vx = rnd.nextFloat() * 120 - 60;
            p.vy = -90 - rnd.nextFloat() * 110;
        }
    }

    void cone(float awayDir) {
        Particle p = add(Particle.Kind.CONE, 0, -30, 0.7f);
        p.vx = awayDir * 160;
        p.vy = -160;
    }

    void plusOne(float playerX) {
        Particle p = add(Particle.Kind.PLUS_ONE, playerX < 0 ? 34 : -34, -56, 0.8f);
        p.vy = -38;
    }

    void update(float dt) {
        for (int i = list.size() - 1; i >= 0; i--) {
            Particle p = list.get(i);
            p.life -= dt;
            if (p.life <= 0) {
                list.remove(i);
                continue;
            }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.vy += p.kind.gravity * dt;
        }
    }
}
