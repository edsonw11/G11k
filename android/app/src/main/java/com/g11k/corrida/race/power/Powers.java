package com.g11k.corrida.race.power;

import java.util.Random;

/**
 * The active power: the shield takes the next bump, the magnet pulls the coins of the next lanes, the turbo is a boost
 * (the race starts it). A new box replaces the active power. Pure timers, no Android.
 */
public final class Powers {
    public static final float SHIELD_TIME = 10f, MAGNET_TIME = 8f;
    /** Coin reach with the magnet (road widths): the next lanes too. */
    public static final float MAGNET_REACH = 0.9f;

    private Power active;
    private float left;

    /** A box was picked: returns the power it gives (never the same twice in a row). */
    public Power pick(Random rnd) {
        Power[] all = Power.values();
        Power p = all[rnd.nextInt(all.length)];
        if (p == active) p = all[(p.ordinal() + 1) % all.length];
        return p;
    }

    public void activate(Power p) {
        active = p == Power.TURBO ? null : p;
        left = p == Power.SHIELD ? SHIELD_TIME : p == Power.MAGNET ? MAGNET_TIME : 0;
    }

    public void update(float dt) {
        if (active == null) return;
        left -= dt;
        if (left <= 0) active = null;
    }

    /** The shield takes a bump: returns true (and the shield is used up) when it was up. */
    public boolean absorbBump() {
        if (active != Power.SHIELD) return false;
        active = null;
        return true;
    }

    public boolean magnet() {
        return active == Power.MAGNET;
    }

    /** The timed power on now (SHIELD or MAGNET), or null. */
    public Power active() {
        return active;
    }

    public float timeLeft() {
        return active == null ? 0 : left;
    }
}
