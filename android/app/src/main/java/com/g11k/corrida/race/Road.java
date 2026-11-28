package com.g11k.corrida.race;

/** The fixed numbers of the pseudo 3D road (the same as G12k's Drive), in world units. */
public final class Road {
    public static final float SEG = 200f;
    /** Half the road width in world units: about 78% of a portrait screen at the bottom, 3 clear lanes. */
    public static final float ROAD_W = 780f;
    /** Things beside the road keep the distance they had on the old, wider road (offsets are in road widths). */
    public static final float SIDE_SCALE = 1200f / ROAD_W;
    /** Obstacles of the same kind in different lanes stay at least this many segments apart (see Traffic and ItemPlacer). */
    public static final int SAME_KIND_GAP = 9;
    /** No window of this many segments may hold an obstacle in every lane: one lane is always free. */
    public static final int WALL_WINDOW = 8;
    public static final float CAM_H = 1000f;
    public static final float CAM_DEPTH = 0.84f;
    public static final float PLAYER_Z = CAM_H * CAM_DEPTH;
    /** Segments drawn ahead of the camera. */
    public static final int DRAW = 110;
    public static final float[] LANES = {-0.62f, 0f, 0.62f};
    /** How close (road widths) catches a coin: generous. */
    public static final float PICK = 0.34f;
    /** How close bumps into an obstacle or a car: forgiving. */
    public static final float HIT = 0.26f;
    /** Passing another car or a cone this close (road widths) without touching it is a near miss. */
    public static final float NEAR = 0.58f;
    /** Segments over which one weather section melts into the next. */
    public static final int FADE_SEGS = 18;
    /** The light bulb button shows this far before a dark place. */
    public static final int PROMPT_SEGS = 70;

    private Road() {
    }
}
