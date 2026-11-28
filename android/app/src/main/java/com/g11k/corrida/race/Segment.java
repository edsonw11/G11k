package com.g11k.corrida.race;

import java.util.ArrayList;
import java.util.List;

/** One short piece of road: it bends (curve) and climbs from y1 to y2. */
public final class Segment {
    public final int index;
    public final float curve, y1, y2;
    public boolean tunnel;
    public final List<Item> items = new ArrayList<>();

    Segment(int index, float curve, float y1, float y2) {
        this.index = index;
        this.curve = curve;
        this.y1 = y1;
        this.y2 = y2;
    }
}
