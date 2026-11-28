package com.g11k.corrida.race;

import java.util.List;

/**
 * Before a tunnel or the night the light bulb button shows. A tap on it turns the bright lights on (and coins appear in
 * the light); without a tap the dim lights turn on by themselves after AUTO_LIGHTS seconds. Out of the dark they turn off.
 */
public final class Headlights {
    public static final float AUTO_LIGHTS = 2f;
    public static final int OFF = 0, DIM = 1, BRIGHT = 2;

    private final List<LightZone> zones;
    private final boolean[] prompted;
    private int level;
    private boolean bulb;
    private float bulbTime;

    Headlights(List<LightZone> zones) {
        this.zones = zones;
        this.prompted = new boolean[zones.size()];
    }

    void update(float dt, float pseg) {
        boolean wanted = false;
        for (int i = 0; i < zones.size(); i++) {
            LightZone z = zones.get(i);
            if (!prompted[i] && pseg >= z.start - Road.PROMPT_SEGS && pseg < z.start) {
                prompted[i] = true;
                if (level < BRIGHT) {
                    bulb = true;
                    bulbTime = 0;
                }
            }
            if (pseg >= z.start - Road.PROMPT_SEGS && pseg <= z.end + 4) wanted = true;
        }
        if (bulb) {
            bulbTime += dt;
            if (bulbTime >= AUTO_LIGHTS) {
                bulb = false;
                if (level < DIM) level = DIM;
            }
        }
        if (!wanted) {
            bulb = false;
            level = OFF;
        }
    }

    /** A tap on the bulb button. Returns true when it turned the bright lights on. */
    boolean tapBulb() {
        if (!bulb) return false;
        bulb = false;
        level = BRIGHT;
        return true;
    }

    /** OFF, DIM or BRIGHT. */
    public int level() {
        return level;
    }

    public boolean on() {
        return level > OFF;
    }

    public boolean bulbShowing() {
        return bulb;
    }

    /** 1 just after the bulb shows, 0 when the lights turn on by themselves. */
    public float bulbLeft() {
        return Math.max(0f, 1f - bulbTime / AUTO_LIGHTS);
    }
}
