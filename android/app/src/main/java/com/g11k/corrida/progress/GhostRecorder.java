package com.g11k.corrida.progress;

import java.io.ByteArrayOutputStream;

/** Samples the lane position of the car while it races, every Ghost.STEP seconds of race time. */
public final class GhostRecorder {
    private static final int MAX_SAMPLES = 4000;

    private ByteArrayOutputStream out = new ByteArrayOutputStream();
    private int count;

    public void reset() {
        out = new ByteArrayOutputStream();
        count = 0;
    }

    /** Call every frame with the race time (seconds since GO) and the car's x. */
    public void sample(float raceTime, float x) {
        while (count * Ghost.STEP <= raceTime && count < MAX_SAMPLES) {
            out.write(Ghost.quantize(x));
            count++;
        }
    }

    /** The run so far as a ghost, or null when nothing was recorded. */
    public Ghost build() {
        return count == 0 ? null : new Ghost(out.toByteArray());
    }
}
