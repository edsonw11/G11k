package com.g11k.corrida.race;

/** A screen space effect. x is measured from the middle of the screen, y from the bottom (negative is up). */
public final class Particle {
    public enum Kind {
        /** A little star. */
        SPARK(400),
        /** A cone knocked into the air. */
        CONE(400),
        /** Water thrown up by the wheels. */
        DROP(400),
        /** +1 floating up after a near miss. */
        PLUS_ONE(0);

        final float gravity;

        Kind(float gravity) {
            this.gravity = gravity;
        }
    }

    public final Kind kind;
    public float x, y, vx, vy, life;

    Particle(Kind kind, float x, float y, float life) {
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.life = life;
    }
}
