package com.g11k.corrida.race;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The other cars: a few at the start, more and more as the race goes on. Overtake them; touching one is a bump.
 * Fair by construction: cars in different lanes start at least SPAWN_GAP segments apart and a car that closes in on a car
 * of another lane within LOCK_GAP takes its speed, so two cars of different lanes are never side by side and, with the
 * cone patterns (ItemPlacer), no window of Road.WALL_WINDOW segments holds an obstacle in all three lanes.
 */
public final class Traffic {
    public static final float MIN_SPEED = 2200f, SPEED_RANGE = 800f;
    /** Cars turn off the road this many segments before the finish line, so the finish stays clear. */
    static final int CLEAR_BEFORE_FINISH = 30;
    /** Minimum distance (segments) between cars of different lanes when one is added, and when speeds get locked. */
    static final int SPAWN_GAP = 36, LOCK_GAP = 32, SAME_LANE_GAP = 16, SAME_LANE_LOCK = 12;

    public final List<TrafficCar> cars = new ArrayList<>();
    private final Random rnd;
    private final Track track;
    private final float density;
    private float spawnTimer = 5f;
    /** Race seconds before which no ordinary car is added (the tutorial). */
    private float quietUntil;

    Traffic(Track track, Random rnd) {
        this.track = track;
        this.rnd = rnd;
        this.density = track.spec.trafficDensity;
    }

    /** The cars of the start of the race: spread over the road ahead. */
    void populate() {
        place(80, 220, Math.round(4 * density));
    }

    private float limit() {
        return (track.finishSeg - CLEAR_BEFORE_FINISH) * Road.SEG;
    }

    /** True when a car in this lane at z keeps its distance from every car already on the road. */
    boolean roomFor(float z, int lane) {
        for (TrafficCar o : cars) {
            float gap = Math.abs(o.z - z) / Road.SEG;
            boolean same = Math.abs(o.offset - Road.LANES[lane]) < 0.1f;
            if (gap < (same ? SAME_LANE_GAP : SPAWN_GAP)) return false;
        }
        return true;
    }

    private boolean add(float z, int lane) {
        if (!roomFor(z, lane)) return false;
        TrafficCar t = new TrafficCar();
        t.z = z;
        t.offset = Road.LANES[lane];
        t.speed = MIN_SPEED + rnd.nextFloat() * SPEED_RANGE;
        t.color = rnd.nextInt(3);
        cars.add(t);
        return true;
    }

    /** A rival is added even when it is tight: its place is chosen by Rivals, the traffic makes room (see roomFor). */
    TrafficCar addRival(float z, int lane, String name, int color) {
        for (int i = cars.size() - 1; i >= 0; i--) {
            TrafficCar o = cars.get(i);
            float gap = Math.abs(o.z - z) / Road.SEG;
            boolean same = Math.abs(o.offset - Road.LANES[lane]) < 0.1f;
            if (!o.rival() && gap < (same ? SAME_LANE_GAP : SPAWN_GAP)) cars.remove(i);
        }
        TrafficCar t = new TrafficCar();
        t.z = z;
        t.offset = Road.LANES[lane];
        t.color = color % 3;
        t.name = name;
        cars.add(t);
        return t;
    }

    void place(int fromSeg, int toSeg, int count) {
        for (int i = 0; i < count; i++) add((fromSeg + (toSeg - fromSeg) * i / (float) count) * Road.SEG, rnd.nextInt(3));
    }

    /** No ordinary car on the road or added until the race clock reaches seconds (rivals stay). */
    void quietUntil(float seconds) {
        quietUntil = seconds;
        for (int i = cars.size() - 1; i >= 0; i--) if (!cars.get(i).rival()) cars.remove(i);
    }

    /** A new car far ahead every few seconds, more often later in the race. */
    void spawn(float dt, float pz, float progress, float raceTime) {
        if (density <= 0 || progress < 0.03f || raceTime < quietUntil) return;
        spawnTimer -= dt;
        if (spawnTimer > 0) return;
        spawnTimer = (4.5f - 2.5f * Math.min(1f, (progress - 0.03f) / 0.6f) + rnd.nextFloat()) / density;
        float tz = pz + 100 * Road.SEG;
        if (tz > limit() - 8 * Road.SEG) return;
        int l = rnd.nextInt(3);
        for (int k = 0; k < 3; k++) if (add(tz, (l + k) % 3)) return;
    }

    void update(float dt, PlayerCar car, RaceEvents ev) {
        float pz = car.playerZ();
        float limit = limit(), end = (track.size() - 2) * Road.SEG;
        keepApart(pz);
        for (int i = cars.size() - 1; i >= 0; i--) {
            TrafficCar t = cars.get(i);
            t.z += t.speed * dt;
            if (t.flash > 0) t.flash = Math.max(0, t.flash - dt);
            if (t.rival()) {
                t.z = Math.min(t.z, end);
                if (t.z > pz) t.passed = false; // it can be passed again
            } else if (t.z < car.z - 2 * Road.SEG || t.z >= limit) { // left behind, or turned into a side street
                cars.remove(i);
                continue;
            }
            float dz = t.z - pz;
            if (!t.passed && t.z < pz) {
                t.passed = true;
                if (!t.hit) {
                    ev.onOvertake();
                    float dx = Math.abs(t.offset - car.x);
                    if (dx > Road.HIT + 0.05f && dx < Road.NEAR && car.jumpY < 6 && car.speed > 1500) ev.onNearMiss();
                }
            }
            if (!t.hit && car.jumpY < 6 && dz > -80 && dz < 120 && Math.abs(t.offset - car.x) < Road.HIT + 0.05f) {
                t.hit = true;
                t.flash = HIT_FLASH;
                ev.onBump(t.offset < car.x ? -1 : 1, true);
            }
        }
    }

    /** Seconds the car that hit the player blinks. */
    public static final float HIT_FLASH = 1.2f;
    /** A car this far ahead of the player (segments) is too small to see: it may vanish to make room for a rival. */
    static final int FAR_AHEAD = 30;

    /**
     * A faster car that closes in on a car of another lane (or the same lane) takes the speed of the one ahead. A rival
     * keeps its own speed: the ordinary car in its way takes it, or leaves the road when it is far out of sight; a rival
     * that catches a car near the player waits behind it.
     */
    private void keepApart(float pz) {
        int n = cars.size();
        boolean removed = false;
        for (int a = 0; a < n; a++) {
            TrafficCar x = cars.get(a);
            for (int b = a + 1; b < n; b++) {
                TrafficCar y = cars.get(b);
                if (x.gone || y.gone) continue;
                TrafficCar behind = x.z <= y.z ? x : y, ahead = behind == x ? y : x;
                if (behind.speed <= ahead.speed || (behind.rival() && ahead.rival())) continue;
                boolean same = Math.abs(x.offset - y.offset) < 0.1f;
                if (ahead.z - behind.z >= (same ? SAME_LANE_LOCK : LOCK_GAP) * Road.SEG) continue;
                if (!behind.rival()) behind.speed = ahead.speed;
                else if (ahead.z - pz > FAR_AHEAD * Road.SEG) {
                    ahead.gone = true;
                    removed = true;
                } else {
                    behind.speed = ahead.speed;
                }
            }
        }
        if (removed) for (int i = n - 1; i >= 0; i--) if (cars.get(i).gone) cars.remove(i);
    }

    void clear() {
        for (int i = cars.size() - 1; i >= 0; i--) if (!cars.get(i).rival()) cars.remove(i);
    }
}
