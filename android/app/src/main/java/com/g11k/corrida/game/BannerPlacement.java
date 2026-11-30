package com.g11k.corrida.game;

/**
 * Where a big banner (BATEU NO CONE!, NOITE!...) is drawn so it never covers the house chip. Pure: the renderer draws
 * the text at the returned spot. The text box is the pixel font box from Layout.pixelTextWidth and 7 * scale high.
 */
public final class BannerPlacement {
    /** Gap between the chip and a banner moved beside or under it, and the side margin of the view. */
    public static final float GAP = 4f, MARGIN = 6f;

    private BannerPlacement() {
    }

    /**
     * The spot {x, y, scale} of the top left corner of the banner. For each scale from the wanted one down to 1 it tries,
     * in order: centered at y, right of the chip at y, centered under the chip. The first spot that fits the view and does
     * not touch the chip wins. The banner keeps its place whenever the chip is not in the way.
     */
    public static float[] place(String text, int wantScale, int viewW, float y, float[] chip) {
        float right = chip[0] + chip[2] + GAP;
        float under = chip[1] + chip[3] + GAP;
        for (int s = wantScale; s >= 1; s--) {
            float w = Layout.pixelTextWidth(text, s), h = 7 * s;
            float centered = viewW / 2f - w / 2f;
            if (fits(centered, w, viewW) && clear(centered, y, w, h, chip)) return new float[]{centered, y, s};
            if (fits(right, w, viewW) && clear(right, y, w, h, chip)) return new float[]{right, y, s};
            if (fits(centered, w, viewW) && clear(centered, under, w, h, chip)) return new float[]{centered, under, s};
        }
        float w = Layout.pixelTextWidth(text, 1);
        return new float[]{viewW / 2f - w / 2f, under, 1};
    }

    private static boolean fits(float x, float w, int viewW) {
        return x >= MARGIN && x + w <= viewW - MARGIN;
    }

    /** True when the banner box and the chip rect do not overlap (touching edges count as clear). */
    static boolean clear(float x, float y, float w, float h, float[] chip) {
        return !(x < chip[0] + chip[2] && chip[0] < x + w && y < chip[1] + chip[3] && chip[1] < y + h);
    }
}
