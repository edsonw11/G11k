package com.g11k.corrida.race;

/** 3, 2, 1, GO: one number every STEP seconds, so the race starts about 2 s after PLAY. */
public final class Countdown {
    public static final float STEP = 0.7f, LENGTH = 3 * STEP;
    public static final int GO = 0;

    private float t;
    private int shown = 4;

    /** Returns the number that just appeared (3, 2, 1, or GO), otherwise -1. */
    int update(float dt) {
        t += dt;
        int n = t >= LENGTH ? GO : 3 - (int) (t / STEP);
        if (n == shown) return -1;
        shown = n;
        return n;
    }

    /** The number on screen: 3, 2, 1, or GO. */
    public int number() {
        return Math.min(3, shown);
    }

    /** 0 when the number appears, 1 when the next one comes. */
    public float phase() {
        return t >= LENGTH ? 1f : t / STEP - (int) (t / STEP);
    }

    public boolean done() {
        return t >= LENGTH;
    }
}
