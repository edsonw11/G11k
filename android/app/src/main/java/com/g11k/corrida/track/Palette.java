package com.g11k.corrida.track;

/** The ground colors of a country (ARGB). The weather look (tint, darkness, fog, snow) is applied on top of these. */
public final class Palette {
    /** The colors of the G12k road. */
    public static final Palette CLASSIC = new Palette(0xFF73BF2E, 0xFF65B026, 0xFF6B6F76, 0xFF63676E, 0xFFE53935, 0xFFFFFFFF,
            0xFFFFFFFF, 0xFFA6E6C4, 0xFF5DA83A);

    public final int grassA, grassB, roadA, roadB, rumbleA, rumbleB, lane, skyline, hills;

    public Palette(int grassA, int grassB, int roadA, int roadB, int rumbleA, int rumbleB, int lane, int skyline, int hills) {
        this.grassA = grassA;
        this.grassB = grassB;
        this.roadA = roadA;
        this.roadB = roadB;
        this.rumbleA = rumbleA;
        this.rumbleB = rumbleB;
        this.lane = lane;
        this.skyline = skyline;
        this.hills = hills;
    }
}
