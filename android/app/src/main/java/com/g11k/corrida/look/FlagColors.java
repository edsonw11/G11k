package com.g11k.corrida.look;

import com.g11k.corrida.track.TrackSpec;

/** Three colors for the progress bar of a country, from its flag. A country this table does not know uses its road edge colors. */
public final class FlagColors {
    private static final String[][] IDS = {
            {"brasil", "brazil"}, {"eua", "usa", "estados"}, {"mexico", "méxico"}, {"canada", "canadá"},
            {"reino", "uk", "unido"}, {"franca", "frança", "france"}, {"espanha", "spain", "espana"},
            {"italia", "itália", "italy"}, {"egito", "egypt"}, {"japao", "japão", "japan"}, {"australia", "austrália"},
            {"noruega", "norway", "polo"}};
    private static final int[][] COLORS = {
            {0xFF2E9B4E, 0xFFFFD23A, 0xFF2A5CC8}, {0xFFD23A3A, 0xFFFFFFFF, 0xFF2A4AA8}, {0xFF2E9B4E, 0xFFFFFFFF, 0xFFD23A3A},
            {0xFFD23A3A, 0xFFFFFFFF, 0xFFD23A3A}, {0xFF2A4AA8, 0xFFFFFFFF, 0xFFD23A3A}, {0xFF2A4AA8, 0xFFFFFFFF, 0xFFD23A3A},
            {0xFFD23A3A, 0xFFFFD23A, 0xFFD23A3A}, {0xFF2E9B4E, 0xFFFFFFFF, 0xFFD23A3A}, {0xFFD23A3A, 0xFFFFFFFF, 0xFF1A1A1A},
            {0xFFFFFFFF, 0xFFD23A3A, 0xFFFFFFFF}, {0xFF2A4AA8, 0xFFFFFFFF, 0xFFD23A3A}, {0xFFD23A3A, 0xFFFFFFFF, 0xFF2A4AA8}};

    private FlagColors() {
    }

    /** Always three colors (ARGB), top to bottom in the bar. */
    public static int[] of(TrackSpec spec) {
        String id = spec.id.toLowerCase();
        for (int i = 0; i < IDS.length; i++) for (String key : IDS[i]) if (id.contains(key)) return COLORS[i];
        return new int[]{spec.palette.rumbleA, spec.palette.rumbleB, spec.palette.rumbleA};
    }
}
