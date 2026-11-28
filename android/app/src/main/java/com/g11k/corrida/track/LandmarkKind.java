package com.g11k.corrida.track;

import java.util.Locale;

/** Big famous places seen beside the road. Each one has a sprite (landmark_name) and a world width. */
public enum LandmarkKind {
    /** Two round granite hills by the sea, with a little cable car between them. */
    TWIN_HILLS(5200f),
    /** A tall waterfall between green cliffs. */
    WATERFALL(4200f),
    /** A city skyline across the water, with a stepped tower. */
    NY_SKYLINE(5600f),
    /** A red suspension bridge between two green hills. */
    GOLDEN_GATE(6000f),
    /** A stepped stone pyramid with a temple on top. */
    MAYA_PYRAMID(4600f),
    /** A needle shaped concrete tower with a round pod. */
    CN_TOWER(2000f),
    /** Snowy peaks over a blue lake. */
    LAKE_PEAKS(6000f),
    /** A tall clock tower with a spire. */
    BIG_BEN(3400f),
    /** An iron lattice tower. */
    EIFFEL(3800f),
    /** A big stone arch. */
    ARC(3600f),
    /** A church with five tall spires. */
    SAGRADA(5000f),
    /** An oval arena with rows of arches. */
    COLOSSEUM(5600f),
    /** A white tower that leans. */
    PISA(2400f),
    /** Three big pyramids in the sand. */
    GIZA(6200f),
    /** A lion with a human face lying in the sand. */
    SPHINX(4200f),
    /** A snow capped volcano. */
    FUJI(6400f),
    /** A five level tower with curved roofs. */
    PAGODA(2600f),
    /** White shells over the harbour. */
    OPERA(6000f),
    /** A giant red rock in the outback. */
    ULURU(6200f),
    /** Two sheer cliffs around a blue fjord. */
    FJORD(6200f),
    /** A striped pole with a globe on a snow mound. */
    POLE(2200f);

    /** Width in world units (the road is 2400 wide). */
    public final float worldWidth;

    LandmarkKind(float worldWidth) {
        this.worldWidth = worldWidth;
    }

    /** The drawable name of the sprite. */
    public String spriteName() {
        return "landmark_" + name().toLowerCase(Locale.ROOT);
    }
}
