package com.g11k.corrida.track;

/** A landmark placed at a fraction of the race (0..1), on one side of the road (offset in road widths, beyond 2.5). */
public final class Landmark {
    public final LandmarkKind kind;
    public final float at, side;
    public final LocalizedText name;

    public Landmark(LandmarkKind kind, float at, float side, LocalizedText name) {
        if (kind == null || name == null) throw new IllegalArgumentException("kind and name are required");
        if (at <= 0.02f || at >= 0.95f) throw new IllegalArgumentException("a landmark stands between 2% and 95% of the race: " + at);
        if (Math.abs(side) < 2.5f) throw new IllegalArgumentException("a landmark stands away from the road (|side| >= 2.5): " + side);
        this.kind = kind;
        this.at = at;
        this.side = side;
        this.name = name;
    }
}
