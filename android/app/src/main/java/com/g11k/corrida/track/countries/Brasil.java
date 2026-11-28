package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** The sample track: a sunny day, a sunset, the night with a tunnel, then rain. Green and yellow road edges. */
public final class Brasil {
    private static final Palette PALETTE = new Palette(0xFF73BF2E, 0xFF65B026, 0xFF6B6F76, 0xFF63676E, 0xFF2E9B4E, 0xFFFFD23A,
            0xFFFFFFFF, 0xFFA6E6C4, 0xFF5DA83A);

    public static final TrackSpec SPEC = TrackSpec.builder("brasil")
            .name("BRASIL", "BRAZIL", "BRASIL")
            .scenery(Scenery.TROPICAL)
            .palette(PALETTE)
            .weather(Weather.NOON, 0.30f)
            .weather(Weather.SUNSET, 0.50f)
            .weather(Weather.NIGHT, 0.75f, 1)
            .weather(Weather.RAIN, 1f)
            .landmark(LandmarkKind.TWIN_HILLS, 0.18f, -3.6f, "PÃO DE AÇÚCAR", "SUGARLOAF MOUNTAIN", "PAN DE AZÚCAR")
            .landmark(LandmarkKind.WATERFALL, 0.86f, 3.4f, "CATARATAS DO IGUAÇU", "IGUAZU FALLS", "CATARATAS DEL IGUAZÚ")
            .traffic(1f)
            .length(3600)
            .shape(1f, 1f)
            .seed(2026)
            .build();

    private Brasil() {
    }
}
