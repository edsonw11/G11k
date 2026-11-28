package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Green fields and hedges in fog, then rain and a night; red phone boxes in the towns. */
public final class ReinoUnido {
    private static final Palette PALETTE = new Palette(0xFF4E9E3F, 0xFF469438, 0xFF4F5359, 0xFF484C52, 0xFFFFFFFF, 0xFFC8102E,
            0xFFFFFFFF, 0xFF9DB9A0, 0xFF6FA06A);

    public static final TrackSpec SPEC = TrackSpec.builder("reino_unido")
            .name("REINO UNIDO", "UNITED KINGDOM", "REINO UNIDO")
            .scenery(Scenery.ENGLISH)
            .palette(PALETTE)
            .weather(Weather.FOG, 0.3f)
            .weather(Weather.RAIN, 0.62f, 1)
            .weather(Weather.NIGHT, 1f)
            .landmark(LandmarkKind.BIG_BEN, 0.8f, -3.3f, "BIG BEN", "BIG BEN", "BIG BEN")
            .traffic(1.3f)
            .length(3500)
            .shape(1.2f, 0.7f)
            .seed(1707)
            .build();

    private ReinoUnido() {
    }
}
