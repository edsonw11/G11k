package com.g11k.corrida.game;

import com.g11k.corrida.testkit.Check;

/** The big banners never cover the house chip: every banner text, widths 320 to 480 (and the 180 unit view), scales 2 and 3. */
public class BannerPlacementTest {
    private static final String[] TEXTS = {
        "FARÓIS!", "JÁ!", "MAIS RÁPIDO!", "PASSOU 10 CARROS!", "PRIMEIRO!", "CERTO!", "QUASE!", "CHEGADA!", "ESCUDO!",
        "BATEU NO CARRO!", "BATEU NO CONE!", "TURBO!", "ÍMÃ!", "MANHÃ!", "SOL!", "PÔR DO SOL!", "NOITE!", "NEVE!",
        "CHUVA!", "NEBLINA!"
    };

    public static void main(String[] args) {
        Check c = new Check("BannerPlacementTest");
        int checked = 0, touching = 0, outside = 0, scaleDown = 0;
        String firstBad = null;
        for (int w = 320; w <= 480; w++) {
            for (int scale = 2; scale <= 3; scale++) {
                for (String text : TEXTS) {
                    for (int top : new int[]{0, 12, 30}) {
                        for (int bob = 0; bob <= 3; bob++) {
                            for (int base : new int[]{52, 116}) {
                                float y = top + base - bob;
                                float[] chip = Layout.exitChip(top);
                                float[] spot = BannerPlacement.place(text, scale, w, y, chip);
                                int s = (int) spot[2];
                                float bw = Layout.pixelTextWidth(text, s), bh = 7 * s;
                                checked++;
                                if (s < 1 || s > scale) scaleDown++;
                                if (spot[0] < 0 || spot[0] + bw > w) outside++;
                                if (overlaps(spot[0], spot[1], bw, bh, chip)) {
                                    touching++;
                                    if (firstBad == null) firstBad = text + " w=" + w + " scale=" + scale + " top=" + top + " y=" + y;
                                }
                            }
                        }
                    }
                }
            }
        }
        c.ok(touching == 0, "the banner never touches the chip (" + checked + " cases" + (firstBad == null ? "" : ", first: " + firstBad) + ")");
        c.ok(outside == 0, "the banner stays inside the view with a margin");
        c.ok(scaleDown == 0, "the scale never goes up and never goes below 1");

        float[] chip = Layout.exitChip(0);
        float[] calm = BannerPlacement.place("BATEU NO CONE!", 3, 320, 52, chip);
        c.ok(calm[0] == 160 - Layout.pixelTextWidth("BATEU NO CONE!", 3) / 2f && calm[1] == 52 && calm[2] == 3,
            "320 wide: the banner stays centered at its own y when the chip is not in the way");

        float[] narrow = BannerPlacement.place("BATEU NO CONE!", 2, 180, 52, chip);
        c.ok(!overlaps(narrow[0], narrow[1], Layout.pixelTextWidth("BATEU NO CONE!", (int) narrow[2]), 7 * narrow[2], chip),
            "180 wide: the centered banner would touch the chip, so it moves");
        c.ok(narrow[1] > 52, "180 wide: it moves under the chip, keeping its size when it fits");
        c.ok(narrow[2] == 2, "180 wide: scale 2 still fits under the chip");

        c.finish();
    }

    /** Independent overlap check: strict overlap, touching edges are clear. */
    private static boolean overlaps(float x, float y, float w, float h, float[] r) {
        return x < r[0] + r[2] && r[0] < x + w && y < r[1] + r[3] && r[1] < y + h;
    }
}
