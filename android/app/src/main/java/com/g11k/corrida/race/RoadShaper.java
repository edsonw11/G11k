package com.g11k.corrida.race;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Lays out the road: eased curves and hills (the G12k addRoad), a random mix of pieces, and a long final straight. */
final class RoadShaper {
    /** Straight segments after the start, before the first piece. */
    static final int START_STRAIGHT = 70;
    /** The finish line is this many segments into the final straight; the car stops RUNOUT after it. */
    static final int FINISH_INTO_STRAIGHT = 60, RUNOUT = 80;

    private final List<Segment> segs = new ArrayList<>();
    private final Random rnd;
    private final float curviness, hilliness;
    private int finishSeg = -1;

    RoadShaper(Random rnd, float curviness, float hilliness) {
        this.rnd = rnd;
        this.curviness = curviness;
        this.hilliness = hilliness;
    }

    List<Segment> segments() {
        return segs;
    }

    int finishSeg() {
        return finishSeg;
    }

    int stopSeg() {
        return finishSeg + RUNOUT;
    }

    /** Builds a road whose finish line is a little after length segments. */
    void layout(int length) {
        add(20, 30, 20, 0, 0);
        int last = -1;
        while (segs.size() < length - FINISH_INTO_STRAIGHT) {
            int roll = rnd.nextInt(6);
            if (roll == last && roll != 0) roll = 0; // never the same kind of piece twice in a row (except curves)
            last = roll;
            piece(roll);
        }
        int before = segs.size();
        add(40, 220, 10, 0, 0);
        finishSeg = before + FINISH_INTO_STRAIGHT;
    }

    private float sign() {
        return rnd.nextBoolean() ? 1 : -1;
    }

    private void piece(int roll) {
        switch (roll) {
            case 0:
            case 1: { // a curve, sometimes over a hill
                int e = 25 + rnd.nextInt(16), h = 25 + rnd.nextInt(36);
                float curve = sign() * (2f + rnd.nextFloat() * 3.5f) * curviness;
                float height = rnd.nextBoolean() ? 0 : sign() * (10 + rnd.nextFloat() * 20) * hilliness;
                add(e, h, e, curve, height);
                break;
            }
            case 2: // a big hill
                add(25, 25, 25, 0, sign() * (20 + rnd.nextFloat() * 15) * hilliness);
                break;
            case 3: // three bumps
                for (int i = 0; i < 3; i++) {
                    add(15, 15, 15, 0, 25 * hilliness);
                    add(15, 15, 15, 0, -25 * hilliness);
                }
                break;
            case 4: // a straight
                add(20, 40 + rnd.nextInt(40), 20, 0, 0);
                break;
            default: { // an S: one way, then the other
                float curve = sign() * (2.5f + rnd.nextFloat() * 2f) * curviness;
                add(30, 40, 30, curve, 0);
                add(30, 40, 30, -curve, 0);
                break;
            }
        }
    }

    private float lastY() {
        return segs.isEmpty() ? 0 : segs.get(segs.size() - 1).y2;
    }

    private void addSegment(float curve, float y) {
        segs.add(new Segment(segs.size(), curve, lastY(), y));
    }

    /** A piece: enter segments easing into the curve, hold, then leave easing out; the height eases over the whole piece. */
    void add(int enter, int hold, int leave, float curve, float height) {
        float startY = lastY();
        float endY = startY + height * Road.SEG;
        int total = enter + hold + leave;
        for (int n = 0; n < enter; n++) addSegment(easeIn(0, curve, (float) n / enter), easeInOut(startY, endY, (float) n / total));
        for (int n = 0; n < hold; n++) addSegment(curve, easeInOut(startY, endY, (float) (enter + n) / total));
        for (int n = 0; n < leave; n++) addSegment(easeInOut(curve, 0, (float) n / leave), easeInOut(startY, endY, (float) (enter + hold + n) / total));
    }

    static float easeIn(float a, float b, float p) {
        return a + (b - a) * p * p;
    }

    static float easeInOut(float a, float b, float p) {
        return a + (b - a) * (float) ((-Math.cos(p * Math.PI) / 2) + 0.5);
    }
}
