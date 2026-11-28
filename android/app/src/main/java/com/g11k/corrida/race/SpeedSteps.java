package com.g11k.corrida.race;

/** Driving clean makes the car faster: +10% every STEP_TIME seconds without a bump, up to +50%. A bump costs two steps. */
public final class SpeedSteps {
    public static final int MAX_LEVEL = 5;
    public static final float STEP_TIME = 4.5f, PER_STEP = 0.1f;
    public static final int BUMP_COST = 2;

    private int level, maxLevel;
    private float clean;

    /** Counts clean time while eligible (moving fast, not spinning). Returns true when a new step was reached. */
    public boolean update(float dt, boolean eligible) {
        if (!eligible) return false;
        clean += dt;
        if (clean >= STEP_TIME && level < MAX_LEVEL) {
            clean = 0;
            level++;
            maxLevel = Math.max(maxLevel, level);
            return true;
        }
        return false;
    }

    public void bump() {
        clean = 0;
        level = Math.max(0, level - BUMP_COST);
    }

    public int level() {
        return level;
    }

    public int maxLevel() {
        return maxLevel;
    }

    /** 1.0 to 1.5. */
    public float multiplier() {
        return 1f + PER_STEP * level;
    }
}
