package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** A pine forest road with many curves, snow in the middle and a snowy night; the grass is frosty even before the snow. */
public final class Canada {
    private static final Palette PALETTE = new Palette(0xFFB4CBAA, 0xFFA9C29F, 0xFF5C626C, 0xFF545A64, 0xFFD62828, 0xFFFFFFFF,
            0xFFFFFFFF, 0xFF9FB4D4, 0xFF6E86AE);

    public static final TrackSpec SPEC = TrackSpec.builder("canada")
            .name("CANADÁ", "CANADA", "CANADÁ")
            .scenery(Scenery.FOREST)
            .palette(PALETTE)
            .weather(Weather.MORNING, 0.3f)
            .weather(Weather.SNOW, 0.65f, 1)
            .weather(Weather.NIGHT, 1f)
            .landmark(LandmarkKind.LAKE_PEAKS, 0.3f, -3.8f, "LAGO NAS MONTANHAS ROCHOSAS", "ROCKY MOUNTAIN LAKE", "LAGO DE LAS MONTAÑAS ROCOSAS")
            .landmark(LandmarkKind.CN_TOWER, 0.84f, 3.2f, "TORRE CN", "CN TOWER", "TORRE CN")
            .traffic(1.2f)
            .length(3500)
            .shape(1.7f, 0.9f)
            .seed(1867)
            .build();

    private Canada() {
    }
}
