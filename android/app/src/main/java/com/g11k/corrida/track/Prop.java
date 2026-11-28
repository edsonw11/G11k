package com.g11k.corrida.track;

import java.util.Locale;

/**
 * Things that stand beside the road. Each one has a sprite (render.PropArt). Add a value here plus its art to grow a scenery.
 * variants is how many looks the sprite has (prop_name_0, prop_name_1); 0 marks the original props whose art has older names.
 */
public enum Prop {
    TREE(0), PALM(0), BUSH(0), HOUSE(0), BUILDING(0), LAMP(0),
    CACTUS(2), PINE(1), SNOW_PINE(1), VINEYARD(1), OLIVE(1), CHERRY(2), DUNE(2), ICE(2), PHONE_BOX(1), NEON(2), ROO_SIGN(1), TOTEM(1),
    ADOBE(2), TORII(1), OBELISK(1), ROCK(2), HEDGE(1), WATER_TOWER(1), CYPRESS(1), MUDHOUSE(1);

    public final int variants;

    Prop(int variants) {
        this.variants = variants;
    }

    /** The drawable name of the sprite for a variant, or null for the original props (loaded by name in render.Sprites). */
    public String spriteName(int variant) {
        if (variants == 0) return null;
        String base = "prop_" + name().toLowerCase(Locale.ROOT);
        return variants > 1 ? base + "_" + Math.floorMod(variant, variants) : base;
    }

    /** Lights and neon signs glow in the dark instead of going dark with the scenery. */
    public boolean glows() {
        return this == LAMP || this == NEON;
    }
}
