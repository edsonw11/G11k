package com.g11k.corrida.race;

/** A place where the headlights are needed: a tunnel or a night section, segments [start, end]. */
public final class LightZone {
    public final int start, end;
    public final boolean tunnel;

    LightZone(int start, int end, boolean tunnel) {
        this.start = start;
        this.end = end;
        this.tunnel = tunnel;
    }
}
