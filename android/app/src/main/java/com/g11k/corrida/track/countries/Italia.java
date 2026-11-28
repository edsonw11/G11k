package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Tall green hills with cypress trees, vines and a town on a hill; the hilliest road of the tour. */
public final class Italia {
    private static final Palette PALETTE = new Palette(0xFF7FAF3C, 0xFF75A436, 0xFF77706A, 0xFF6E6862, 0xFFD0342C, 0xFFFFFFFF,
            0xFFFFFFFF, 0xFFE0A478, 0xFF6C9A48);

    public static final TrackSpec SPEC = TrackSpec.builder("italia")
            .name("ITÁLIA", "ITALY", "ITALIA")
            .scenery(Scenery.TUSCAN)
            .palette(PALETTE)
            .weather(Weather.MORNING, 0.35f)
            .weather(Weather.RAIN, 0.65f, 1)
            .weather(Weather.SUNSET, 1f)
            .landmark(LandmarkKind.COLOSSEUM, 0.35f, -3.8f, "COLISEU", "COLOSSEUM", "COLISEO")
            .landmark(LandmarkKind.PISA, 0.82f, 3.0f, "TORRE DE PISA", "LEANING TOWER OF PISA", "TORRE DE PISA")
            .traffic(1.6f)
            .length(3500)
            .shape(1.1f, 1.8f)
            .seed(1861)
            .build();

    private Italia() {
    }
}
