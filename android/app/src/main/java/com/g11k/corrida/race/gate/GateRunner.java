package com.g11k.corrida.race.gate;

import java.util.ArrayList;
import java.util.List;

/**
 * Watches the gates of a race: each one is resolved once, when the car crosses its line, by the lane it is in. The gate
 * ahead is refreshed from its source first (so it uses what the last answers taught), and the last answer leaves a
 * short flash (green or red) that the renderer reads.
 */
public final class GateRunner {
    /** Frames the flash lasts (60 per second). */
    public static final int FLASH_FRAMES = 40;

    private final List<Gate> gates = new ArrayList<>();
    private final int[] segs;
    private final boolean[] done;
    private int right, wrong;
    private boolean lastRight;
    private int sinceLast = FLASH_FRAMES;

    /** gateSegs[i] is the segment of the line of gates.get(i) (the race computes it from Gate.at). */
    public GateRunner(List<Gate> gates, int[] gateSegs) {
        this.gates.addAll(gates);
        this.segs = gateSegs.clone();
        this.done = new boolean[gates.size()];
        refreshNext();
    }

    public int count() {
        return gates.size();
    }

    public Gate gate(int i) {
        return gates.get(i);
    }

    public int segment(int i) {
        return segs[i];
    }

    public boolean resolved(int i) {
        return done[i];
    }

    /** Returns the outcome of a gate the car just crossed at segment position pseg in lane, or null. */
    public GateOutcome update(float pseg, int lane) {
        if (sinceLast < FLASH_FRAMES) sinceLast++;
        for (int i = 0; i < segs.length; i++) {
            if (done[i] || pseg < segs[i]) continue;
            done[i] = true;
            Gate g = gates.get(i);
            boolean ok = g.correctLane == lane;
            if (ok) right++;
            else wrong++;
            lastRight = ok;
            sinceLast = 0;
            g.answered(ok);
            refreshNext();
            return new GateOutcome(g, ok);
        }
        return null;
    }

    private void refreshNext() {
        for (int i = 0; i < segs.length; i++) {
            if (done[i]) continue;
            gates.set(i, gates.get(i).refreshed());
            return;
        }
    }

    /** 1 right after an answer, down to 0 when the flash is over. */
    public float flash() {
        return 1f - (float) sinceLast / FLASH_FRAMES;
    }

    /** Whether the last answer was right (the flash color). */
    public boolean flashRight() {
        return lastRight;
    }

    public int rightAnswers() {
        return right;
    }

    public int wrongAnswers() {
        return wrong;
    }
}
