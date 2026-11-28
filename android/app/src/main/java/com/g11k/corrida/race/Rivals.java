package com.g11k.corrida.race;

import java.util.ArrayList;
import java.util.List;

/**
 * Two named rival cars that start ahead of the player. Their speed follows a fixed schedule of the race clock (the same
 * speed steps a clean driver gets, times a factor): it never looks at the player, so there is no rubber banding. The
 * player's place is 1 plus the rivals still ahead, and the player wins the place by driving cleaner than they do.
 */
public final class Rivals {
    static final String[] NAMES = {"LEO", "BIA"};
    /** Speed of each rival against a clean driver, how far ahead each starts (segments) and its lane. */
    static final float[] FACTOR = {0.94f, 1.03f};
    static final int[] AHEAD_SEGS = {22, 60};
    static final int[] LANE = {2, 0};
    /** Seconds a rival needs to reach its speed after GO. */
    static final float RAMP = 2f;

    public final List<TrafficCar> cars = new ArrayList<>();
    private final float baseSpeed;
    private boolean active;
    private int place = NAMES.length + 1;

    Rivals(float baseSpeed) {
        this.baseSpeed = baseSpeed;
    }

    public int count() {
        return NAMES.length;
    }

    boolean active() {
        return active;
    }

    /** Puts the rivals on the road, ahead of z (the player's position). Does nothing twice. */
    void enter(Traffic traffic, float z, int aheadExtraSegs) {
        if (active) return;
        active = true;
        for (int i = 0; i < NAMES.length; i++) {
            TrafficCar t = traffic.addRival(z + (AHEAD_SEGS[i] + aheadExtraSegs) * Road.SEG, LANE[i], NAMES[i], i);
            cars.add(t);
        }
    }

    /** Takes the rivals off the road again (before the race starts, for the tutorial). */
    void leave(Traffic traffic) {
        traffic.cars.removeAll(cars);
        cars.clear();
        active = false;
    }

    /** The speed of rival i at race time t: a function of the clock only. */
    float speedAt(int i, float t) {
        int level = Math.min(SpeedSteps.MAX_LEVEL, (int) (t / SpeedSteps.STEP_TIME));
        float ramp = Math.min(1f, Math.max(0f, t) / RAMP);
        return baseSpeed * (1f + SpeedSteps.PER_STEP * level) * FACTOR[i] * ramp;
    }

    void update(float raceTime) {
        for (int i = 0; i < cars.size(); i++) cars.get(i).speed = speedAt(i, raceTime);
    }

    /** 1 to count() + 1: 1 plus the rivals ahead of the player (a rival not on the road yet is ahead). */
    public int position(float playerZ) {
        if (!active) return NAMES.length + 1;
        int p = 1;
        for (TrafficCar t : cars) if (t.z > playerZ) p++;
        return p;
    }

    /** The rival that was just passed, or null. Also remembers the place for the next call. */
    TrafficCar justPassed(float playerZ) {
        int now = position(playerZ);
        TrafficCar who = null;
        if (now < place) {
            for (TrafficCar t : cars) if (t.z < playerZ && (who == null || t.z > who.z)) who = t;
        }
        place = now;
        return who;
    }

    /** The place the player holds now (1 is first). */
    public int place() {
        return place;
    }
}
