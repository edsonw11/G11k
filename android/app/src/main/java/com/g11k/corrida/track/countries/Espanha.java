package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Dry golden hills with olive trees and white houses, under a hot sun. */
public final class Espanha {
    private static final Palette PALETTE = new Palette(0xFFD6B450, 0xFFCCAA48, 0xFF6F6A66, 0xFF67625E, 0xFFC8302E, 0xFFF5C400,
            0xFFFFF0B0, 0xFFD9A860, 0xFFB08A4A);

    public static final TrackSpec SPEC = TrackSpec.builder("espanha")
            .name("ESPANHA", "SPAIN", "ESPAÑA")
            .scenery(Scenery.OLIVE_GROVES)
            .palette(PALETTE)
            .weather(Weather.MORNING, 0.3f)
            .weather(Weather.NOON, 0.65f, 1)
            .weather(Weather.SUNSET, 1f)
            .landmark(LandmarkKind.SAGRADA, 0.78f, -3.8f, "SAGRADA FAMÍLIA", "SAGRADA FAMILIA", "SAGRADA FAMILIA")
            .traffic(1.5f)
            .length(3500)
            .shape(0.8f, 1.1f)
            .seed(1492)
            .build();

    private Espanha() {
    }
}
