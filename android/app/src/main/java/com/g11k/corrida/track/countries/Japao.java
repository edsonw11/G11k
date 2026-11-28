package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Cherry trees, red gates and a winding road; a rainy day, then a neon night in the city. */
public final class Japao {
    private static final Palette PALETTE = new Palette(0xFF86C46A, 0xFF7CBA60, 0xFF474A5C, 0xFF40435A, 0xFFE03A3E, 0xFFFFFFFF,
            0xFFFFFFFF, 0xFFC9A0C0, 0xFF7A8FC0);

    public static final TrackSpec SPEC = TrackSpec.builder("japao")
            .name("JAPÃO", "JAPAN", "JAPÓN")
            .scenery(Scenery.SAKURA)
            .palette(PALETTE)
            .weather(Weather.MORNING, 0.3f)
            .weather(Weather.RAIN, 0.62f)
            .weather(Weather.NIGHT, 1f, 1)
            .landmark(LandmarkKind.FUJI, 0.3f, -3.8f, "MONTE FUJI", "MOUNT FUJI", "MONTE FUJI")
            .landmark(LandmarkKind.PAGODA, 0.82f, 3.2f, "PAGODE", "PAGODA", "PAGODA")
            .traffic(1.8f)
            .length(3500)
            .shape(1.4f, 1.0f)
            .seed(1868)
            .build();

    private Japao() {
    }
}
