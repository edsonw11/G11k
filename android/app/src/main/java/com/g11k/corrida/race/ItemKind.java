package com.g11k.corrida.race;

/** What an item on a segment is: things in the lanes, then things beside the road. */
public enum ItemKind {
    COIN, CONE, RAMP, BOOST,
    /** An item box: gives a Power (race.power). */
    BOX,
    PROP, LANDMARK, FINISH;

    /** In the lanes: the car can touch it. */
    public boolean inLane() {
        return ordinal() <= BOX.ordinal();
    }

    public boolean obstacle() {
        return this == CONE;
    }

    /** Coins, boost pads and boxes glow in the dark. */
    public boolean glows() {
        return this == COIN || this == BOOST || this == BOX;
    }
}
