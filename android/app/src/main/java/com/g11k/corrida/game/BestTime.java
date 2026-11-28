package com.g11k.corrida.game;

/** The best race time so far (seconds, 0 = none yet). Saved by the activity. */
public final class BestTime {
    private float best;

    public float get() {
        return best;
    }

    public void set(float seconds) {
        best = seconds > 0 ? seconds : 0;
    }

    public boolean exists() {
        return best > 0;
    }

    /** Offers a new time. Returns true when it is a new record. */
    public boolean offer(float seconds) {
        if (seconds <= 0) return false;
        if (best > 0 && seconds >= best) return false;
        best = seconds;
        return true;
    }
}
