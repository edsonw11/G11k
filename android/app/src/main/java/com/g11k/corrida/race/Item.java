package com.g11k.corrida.race;

import com.g11k.corrida.track.Landmark;
import com.g11k.corrida.track.Prop;

/** Something on a segment. offset is across the road in road widths (0 middle, +-1 the edges). */
public final class Item {
    public final ItemKind kind;
    public final float offset;
    public final int variant;
    /** Set for PROP items. */
    public final Prop prop;
    /** Set for LANDMARK items. */
    public final Landmark landmark;
    public boolean gone;

    Item(ItemKind kind, float offset, int variant, Prop prop, Landmark landmark) {
        this.kind = kind;
        this.offset = offset;
        this.variant = variant;
        this.prop = prop;
        this.landmark = landmark;
    }
}
