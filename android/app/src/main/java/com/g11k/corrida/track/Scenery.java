package com.g11k.corrida.track;

/**
 * A set of roadside props: what grows on the countryside stretches, what stands in the towns, and the horizon.
 * The road alternates: a town every townEvery segments, townLength segments long.
 */
public enum Scenery {
    /** Palms, trees and small houses; towns with buildings and street lamps. */
    TROPICAL(new Prop[]{Prop.PALM, Prop.TREE, Prop.PALM, Prop.HOUSE, Prop.BUSH}, new Prop[]{Prop.BUILDING, Prop.LAMP, Prop.BUILDING}, Skyline.CITY, 700, 220),
    /** Trees, bushes and houses (the G12k city road). */
    COUNTRYSIDE(new Prop[]{Prop.TREE, Prop.TREE, Prop.HOUSE, Prop.BUSH}, new Prop[]{Prop.BUILDING, Prop.LAMP, Prop.BUILDING}, Skyline.HILLS, 900, 200),
    /** A desert highway: cactus, red rocks and a water tower, with the odd roadside town. */
    DESERT(new Prop[]{Prop.CACTUS, Prop.ROCK, Prop.CACTUS, Prop.BUSH, Prop.ROCK, Prop.CACTUS, Prop.WATER_TOWER},
            new Prop[]{Prop.BUILDING, Prop.LAMP, Prop.BUILDING, Prop.WATER_TOWER}, Skyline.MESA, 1200, 180, SkyFx.NONE, false),
    /** Cactus and colorful adobe houses under a volcano. */
    MEXICAN(new Prop[]{Prop.CACTUS, Prop.ADOBE, Prop.CACTUS, Prop.ROCK, Prop.ADOBE, Prop.BUSH},
            new Prop[]{Prop.ADOBE, Prop.LAMP, Prop.ADOBE, Prop.ADOBE}, Skyline.VOLCANO, 600, 260, SkyFx.NONE, false),
    /** A pine forest with the odd totem pole; snow on the trees. */
    FOREST(new Prop[]{Prop.PINE, Prop.SNOW_PINE, Prop.PINE, Prop.TOTEM, Prop.SNOW_PINE, Prop.BUSH, Prop.PINE},
            new Prop[]{Prop.HOUSE, Prop.LAMP, Prop.SNOW_PINE, Prop.HOUSE}, Skyline.PEAKS, 1300, 160, SkyFx.NONE, true),
    /** Hedges, green fields, red phone boxes in the towns. */
    ENGLISH(new Prop[]{Prop.HEDGE, Prop.TREE, Prop.HEDGE, Prop.TREE, Prop.HOUSE, Prop.BUSH},
            new Prop[]{Prop.BUILDING, Prop.PHONE_BOX, Prop.LAMP, Prop.BUILDING, Prop.PHONE_BOX}, Skyline.HILLS, 800, 240, SkyFx.NONE, false),
    /** Rows of vines and small farm houses. */
    VINEYARDS(new Prop[]{Prop.VINEYARD, Prop.VINEYARD, Prop.TREE, Prop.VINEYARD, Prop.HOUSE, Prop.BUSH},
            new Prop[]{Prop.HOUSE, Prop.LAMP, Prop.BUILDING}, Skyline.ROLLING, 900, 200, SkyFx.NONE, false),
    /** Olive trees on dry hills, white houses. */
    OLIVE_GROVES(new Prop[]{Prop.OLIVE, Prop.OLIVE, Prop.ROCK, Prop.OLIVE, Prop.HOUSE, Prop.BUSH},
            new Prop[]{Prop.HOUSE, Prop.LAMP, Prop.BUILDING, Prop.HOUSE}, Skyline.ROLLING, 800, 240, SkyFx.NONE, false),
    /** Cypress trees, olive trees and vines on tall hills, a town on a hill. */
    TUSCAN(new Prop[]{Prop.CYPRESS, Prop.OLIVE, Prop.CYPRESS, Prop.VINEYARD, Prop.HOUSE, Prop.BUSH},
            new Prop[]{Prop.BUILDING, Prop.LAMP, Prop.HOUSE, Prop.BUILDING}, Skyline.ROOFS, 700, 240, SkyFx.NONE, false),
    /** Sand dunes, palms, obelisks and mud houses, with the heat haze at noon. */
    NILE(new Prop[]{Prop.PALM, Prop.DUNE, Prop.DUNE, Prop.ROCK, Prop.PALM, Prop.OBELISK},
            new Prop[]{Prop.MUDHOUSE, Prop.PALM, Prop.OBELISK, Prop.MUDHOUSE}, Skyline.DUNES, 1000, 220, SkyFx.HAZE, false),
    /** Cherry trees, red gates and neon signs in the towns. */
    SAKURA(new Prop[]{Prop.CHERRY, Prop.CHERRY, Prop.TORII, Prop.BUSH, Prop.CHERRY, Prop.HOUSE},
            new Prop[]{Prop.NEON, Prop.BUILDING, Prop.NEON, Prop.LAMP, Prop.BUILDING}, Skyline.CITY, 500, 300, SkyFx.NONE, false),
    /** Red earth, rocks, kangaroo signs and bushes; very few towns; heat haze. */
    OUTBACK(new Prop[]{Prop.ROCK, Prop.BUSH, Prop.ROO_SIGN, Prop.ROCK, Prop.BUSH, Prop.DUNE},
            new Prop[]{Prop.HOUSE, Prop.LAMP, Prop.ROO_SIGN}, Skyline.MESA, 1500, 140, SkyFx.HAZE, false),
    /** Snowy pines and ice blocks under the northern lights. */
    ARCTIC(new Prop[]{Prop.SNOW_PINE, Prop.ICE, Prop.ICE, Prop.SNOW_PINE, Prop.ICE, Prop.SNOW_PINE},
            new Prop[]{Prop.HOUSE, Prop.LAMP, Prop.SNOW_PINE}, Skyline.PEAKS, 1400, 160, SkyFx.AURORA, true);

    private final Prop[] country, town;
    public final Skyline skyline;
    public final int townEvery, townLength;
    public final SkyFx fx;
    /** Snow keeps falling at night (the ground look has no night snow, so the sky shows it). */
    public final boolean nightSnow;

    Scenery(Prop[] country, Prop[] town, Skyline skyline, int townEvery, int townLength) {
        this(country, town, skyline, townEvery, townLength, SkyFx.NONE, false);
    }

    Scenery(Prop[] country, Prop[] town, Skyline skyline, int townEvery, int townLength, SkyFx fx, boolean nightSnow) {
        this.country = country;
        this.town = town;
        this.skyline = skyline;
        this.townEvery = townEvery;
        this.townLength = townLength;
        this.fx = fx;
        this.nightSnow = nightSnow;
    }

    /** The prop for the n-th roadside slot, in town or on the countryside. */
    public Prop pick(int n, boolean inTown) {
        Prop[] set = inTown ? town : country;
        return set[Math.floorMod(n, set.length)];
    }

    public boolean inTown(int seg) {
        return Math.floorMod(seg, townEvery) >= townEvery - townLength;
    }

    /** Every prop this scenery can show (country and town). */
    public java.util.Set<Prop> props() {
        java.util.Set<Prop> all = new java.util.LinkedHashSet<>(java.util.Arrays.asList(country));
        all.addAll(java.util.Arrays.asList(town));
        return all;
    }
}
