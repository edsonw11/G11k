package com.g11k.corrida.race;

/**
 * A ghost car to race against (the best run of this country). The game gives one with Race.setGhost and the renderer draws
 * it translucent in the lane it used at the same race time. Times are race seconds since GO, x is in road widths.
 */
public interface GhostSource {
    /** Where the ghost is across the road at race time t (road widths). */
    float xAt(float t);

    /**
     * Where the ghost is along the road at race time t (same distance as PlayerCar.playerZ()), or NaN when the source only
     * knows the lane track: then the ghost is drawn GHOST_AHEAD_SEGS segments ahead of the player, as a lane pacer.
     */
    default float zAt(float t) {
        return Float.NaN;
    }

    /** Segments ahead of the player where a lane-only ghost is drawn. */
    int GHOST_AHEAD_SEGS = 7;
}
